
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './Cart.css'

function Cart() {
    const navigate = useNavigate()
    const user = JSON.parse(localStorage.getItem('loggedInUser') || 'null')

    const [cart, setCart] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [checkout, setCheckout] = useState(false)
    const [paymentMethod, setPaymentMethod] = useState('UPI')
    const [address, setAddress] = useState({
        fullName: '',
        mobile: '',
        pincode: '',
        city: '',
        state: '',
        houseAddress: ''
    })

    const loadCart = async () => {
        if (!user?.id) {
            navigate('/login')
            return
        }

        try {
            const response = await fetch(
                `http://localhost:8080/api/cart/${user.id}`
            )
            if (!response.ok) throw new Error('Unable to load cart')

            setCart(await response.json())
            setError('')
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadCart()
    }, [])

    const updateQuantity = async (itemId, quantity) => {
        if (quantity < 1) return

        try {
            const response = await fetch(
                `http://localhost:8080/api/cart/${user.id}/items/${itemId}`,
                {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ quantity })
                }
            )

            if (!response.ok) throw new Error('Quantity update failed')
            setCart(await response.json())
        } catch (err) {
            alert(err.message)
        }
    }

    const removeItem = async (itemId) => {
        try {
            const response = await fetch(
                `http://localhost:8080/api/cart/${user.id}/items/${itemId}`,
                { method: 'DELETE' }
            )

            if (!response.ok) throw new Error('Unable to remove product')
            setCart(await response.json())
        } catch (err) {
            alert(err.message)
        }
    }

    const clearCart = async () => {
        if (!window.confirm('Are you sure you want to clear your cart?')) return

        try {
            const response = await fetch(
                `http://localhost:8080/api/cart/${user.id}/clear`,
                { method: 'DELETE' }
            )

            if (!response.ok) throw new Error('Unable to clear cart')
            await loadCart()
        } catch (err) {
            alert(err.message)
        }
    }

    const handleAddressChange = (event) => {
        const { name, value } = event.target
        setAddress(previous => ({ ...previous, [name]: value }))
    }

    const handleCheckout = (event) => {
        event.preventDefault()

        if (!Object.values(address).every(value => value.trim())) {
            alert('Please fill all delivery address details.')
            return
        }

        if (!/^[6-9]\d{9}$/.test(address.mobile)) {
            alert('Please enter a valid 10-digit mobile number.')
            return
        }

        if (!/^\d{6}$/.test(address.pincode)) {
            alert('Please enter a valid 6-digit PIN code.')
            return
        }

        alert(
            'Delivery details saved on this page. Next we will connect the backend Order API and real payment gateway. No payment has been taken.'
        )
    }

    if (loading) {
        return <div className="cart-message">Loading your cart...</div>
    }

    if (error) {
        return (
            <div className="cart-message">
                {error}
                <button onClick={loadCart}>Retry</button>
            </div>
        )
    }

    const items = cart?.items || []
    const total = Number(cart?.totalAmount || 0)

    return (
        <div className="cart-page">
            <header className="cart-header">
                <div className="cart-logo" onClick={() => navigate('/home')}>
                    My<span>Shoping</span>Cart
                </div>
                <button onClick={() => navigate('/home')}>
                    Continue Shopping
                </button>
            </header>

            <main className="cart-container">
                <div className="cart-title">
                    <div>
                        <h1>{checkout ? 'Checkout' : 'My Shopping Cart'}</h1>
                        <p>{cart?.totalItems || 0} items in your cart</p>
                    </div>

                    {items.length > 0 && !checkout && (
                        <button className="clear-cart-btn" onClick={clearCart}>
                            Clear Cart
                        </button>
                    )}
                </div>

                {items.length === 0 ? (
                    <div className="empty-cart">
                        <div className="empty-cart-icon">🛒</div>
                        <h2>Your cart is empty!</h2>
                        <p>Looks like you haven't added anything to your cart yet.</p>
                        <button onClick={() => navigate('/home')}>
                            Start Shopping
                        </button>
                    </div>
                ) : checkout ? (
                    <div className="checkout-layout">
                        <form className="checkout-form" onSubmit={handleCheckout}>
                            <h2>1. Delivery Address</h2>

                            <div className="address-grid">
                                <input name="fullName" placeholder="Full Name"
                                       value={address.fullName} onChange={handleAddressChange} required />

                                <input name="mobile" placeholder="10-digit Mobile Number"
                                       value={address.mobile} onChange={handleAddressChange}
                                       maxLength="10" required />

                                <input name="pincode" placeholder="6-digit PIN Code"
                                       value={address.pincode} onChange={handleAddressChange}
                                       maxLength="6" required />

                                <input name="city" placeholder="City"
                                       value={address.city} onChange={handleAddressChange} required />

                                <input name="state" placeholder="State"
                                       value={address.state} onChange={handleAddressChange} required />

                                <textarea name="houseAddress"
                                          placeholder="House No., Street, Area, Landmark"
                                          value={address.houseAddress}
                                          onChange={handleAddressChange} required />
                            </div>

                            <h2>2. Select Payment Method</h2>

                            <div className="payment-options">
                                {[
                                    ['UPI', 'UPI - Google Pay, PhonePe, Paytm, BHIM'],
                                    ['CARD', 'Credit / Debit Card'],
                                    ['NETBANKING', 'Net Banking'],
                                    ['WALLET', 'Wallets'],
                                    ['COD', 'Cash on Delivery']
                                ].map(([value, label]) => (
                                    <label className="payment-option" key={value}>
                                        <input
                                            type="radio"
                                            name="paymentMethod"
                                            value={value}
                                            checked={paymentMethod === value}
                                            onChange={() => setPaymentMethod(value)}
                                        />
                                        <span>{label}</span>
                                    </label>
                                ))}
                            </div>

                            <button type="submit" className="checkout-btn">
                                Continue with {paymentMethod === 'COD' ? 'Cash on Delivery' : paymentMethod}
                            </button>

                            <button type="button" className="back-cart-btn"
                                    onClick={() => setCheckout(false)}>
                                Back to Cart
                            </button>
                        </form>

                        <aside className="cart-summary">
                            <h2>Order Summary</h2>
                            {items.map(item => (
                                <div key={item.cartItemId}>
                                    <span>{item.productName} × {item.quantity}</span>
                                    <strong>₹{Number(item.totalPrice).toLocaleString('en-IN')}</strong>
                                </div>
                            ))}
                            <hr />
                            <div>
                                <span>Delivery Charges</span>
                                <strong className="free-delivery">FREE</strong>
                            </div>
                            <div className="cart-grand-total">
                                <span>Total Amount</span>
                                <strong>₹{total.toLocaleString('en-IN')}</strong>
                            </div>
                            <p className="secure-note">🔒 Secure Checkout</p>
                        </aside>
                    </div>
                ) : (
                    <div className="cart-layout">
                        <section className="cart-items">
                            {items.map(item => (
                                <article className="cart-item" key={item.cartItemId}>
                                    <div className="cart-item-image">
                                        {item.imageUrl ? (
                                            <img src={item.imageUrl} alt={item.productName}
                                                 onError={event => {
                                                     event.currentTarget.style.display = 'none'
                                                 }} />
                                        ) : <span>🛍️</span>}
                                    </div>

                                    <div className="cart-item-details">
                                        <h3>{item.productName}</h3>
                                        <p>{item.brand || 'MyShopingCart'}</p>
                                        <strong>₹{Number(item.price).toLocaleString('en-IN')}</strong>

                                        <div className="quantity-control">
                                            <button disabled={item.quantity <= 1}
                                                    onClick={() => updateQuantity(item.cartItemId, item.quantity - 1)}>
                                                −
                                            </button>
                                            <span>{item.quantity}</span>
                                            <button onClick={() => updateQuantity(item.cartItemId, item.quantity + 1)}>
                                                +
                                            </button>
                                        </div>

                                        <button className="remove-item-btn"
                                                onClick={() => removeItem(item.cartItemId)}>
                                            Remove
                                        </button>
                                    </div>

                                    <div className="cart-item-total">
                                        ₹{Number(item.totalPrice).toLocaleString('en-IN')}
                                    </div>
                                </article>
                            ))}
                        </section>

                        <aside className="cart-summary">
                            <h2>Price Details</h2>
                            <div>
                                <span>Total Items</span>
                                <strong>{cart.totalItems}</strong>
                            </div>
                            <div>
                                <span>Subtotal</span>
                                <strong>₹{total.toLocaleString('en-IN')}</strong>
                            </div>
                            <div>
                                <span>Delivery Charges</span>
                                <strong className="free-delivery">FREE</strong>
                            </div>
                            <hr />
                            <div className="cart-grand-total">
                                <span>Total Amount</span>
                                <strong>₹{total.toLocaleString('en-IN')}</strong>
                            </div>
                            <button className="checkout-btn"
                                    onClick={() => setCheckout(true)}>
                                Proceed to Checkout
                            </button>
                            <p className="secure-note">🔒 Safe and secure shopping</p>
                        </aside>
                    </div>
                )}
            </main>
        </div>
    )
}

export default Cart
