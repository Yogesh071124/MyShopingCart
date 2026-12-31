
import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import './ProductDetails.css'

function ProductDetails() {
    const { id } = useParams()
    const navigate = useNavigate()

    const [product, setProduct] = useState(null)
    const [variants, setVariants] = useState([])
    const [selectedVariant, setSelectedVariant] = useState(null)
    const [quantity, setQuantity] = useState(1)
    const [loading, setLoading] = useState(true)
    const [variantLoading, setVariantLoading] = useState(true)
    const [error, setError] = useState('')
    const [imageError, setImageError] = useState(false)
    const [addingToCart, setAddingToCart] = useState(false)

    useEffect(() => {
        const fetchProductDetails = async () => {
            setLoading(true)
            setVariantLoading(true)
            setError('')
            setProduct(null)
            setVariants([])
            setSelectedVariant(null)
            setQuantity(1)
            setImageError(false)

            try {
                const productResponse = await fetch(
                    `http://localhost:8080/api/products/${id}`
                )

                if (!productResponse.ok) {
                    throw new Error('Product not found')
                }

                const productData = await productResponse.json()
                setProduct(productData)

                setLoading(false)

                try {
                    const variantResponse = await fetch(
                        `http://localhost:8080/api/products/${id}/variants`
                    )

                    if (!variantResponse.ok) {
                        throw new Error('Unable to load product variants')
                    }

                    const variantData = await variantResponse.json()

                    const activeVariants = Array.isArray(variantData)
                        ? variantData.filter(variant => variant.active)
                        : []

                    setVariants(activeVariants)

                    if (activeVariants.length > 0) {
                        setSelectedVariant(activeVariants[0])
                    }
                } catch (variantError) {
                    console.error('Variant loading error:', variantError)
                    setVariants([])
                } finally {
                    setVariantLoading(false)
                }

            } catch (err) {
                setError(err.message || 'Unable to load product')
                setLoading(false)
                setVariantLoading(false)
            }
        }

        fetchProductDetails()
    }, [id])

    const availableStock = selectedVariant
        ? Number(selectedVariant.stockQuantity || 0)
        : Number(product?.stockQuantity || 0)

    const inStock = availableStock > 0

    const handleVariantSelection = (variant) => {
        setSelectedVariant(variant)
        setQuantity(1)
    }

    const handleAddToCart = async (buyNow = false) => {
        const loggedInUser = JSON.parse(
            localStorage.getItem('loggedInUser') || 'null'
        )

        if (!loggedInUser?.id) {
            alert('Please login first')
            navigate('/login')
            return
        }

        if (!product) {
            alert('Product information is unavailable')
            return
        }

        if (variantLoading) {
            alert('Please wait while product variants are loading')
            return
        }

        if (variants.length > 0 && !selectedVariant) {
            alert('Please select a product variant')
            return
        }

        if (!inStock) {
            alert('Selected variant is out of stock')
            return
        }

        if (quantity > availableStock) {
            alert('Requested quantity exceeds available stock')
            return
        }

        setAddingToCart(true)

        try {
            const requestBody = {
                productId: product.id,
                quantity: quantity
            }

            if (selectedVariant) {
                requestBody.variantId = selectedVariant.id
            }

            const response = await fetch(
                `http://localhost:8080/api/cart/${loggedInUser.id}/add`,
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(requestBody)
                }
            )

            if (!response.ok) {
                let message = 'Unable to add product to cart'

                try {
                    const errorData = await response.json()
                    message = errorData.message || message
                } catch {
                    const errorText = await response.text()
                    message = errorText || message
                }

                throw new Error(message)
            }

            if (buyNow) {
                navigate('/cart')
            } else {
                alert('Product added to cart successfully!')
            }

        } catch (err) {
            alert(err.message)
        } finally {
            setAddingToCart(false)
        }
    }

    if (loading) {
        return (
            <div className="product-message">
                <div className="details-loader"></div>
                Loading product...
            </div>
        )
    }

    if (error || !product) {
        return (
            <div className="product-message">
                <h2>Product Not Found</h2>
                <p>{error || 'This product is unavailable.'}</p>
                <button onClick={() => navigate('/home')}>
                    Back to Home
                </button>
            </div>
        )
    }

    const originalPrice = Number(product.price || 0)
    const discount = Number(product.discountPercentage || 0)

    const discountedPrice =
        originalPrice - (originalPrice * discount / 100)

    const savings = originalPrice - discountedPrice

    return (
        <div className="product-details-page">

            <header className="details-header">

                <h2 onClick={() => navigate('/home')}>
                    My<span>Shoping</span>Cart
                </h2>

                <div className="details-header-actions">
                    <button
                        className="back-home-btn"
                        onClick={() => navigate('/home')}
                    >
                        ← Continue Shopping
                    </button>

                    <button onClick={() => navigate('/cart')}>
                        🛒 Go to Cart
                    </button>
                </div>

            </header>

            <div className="product-breadcrumb">
                <span onClick={() => navigate('/home')}>Home</span>
                <span> / </span>
                <span>{product.categoryName || 'Products'}</span>
                <span> / </span>
                <strong>{product.name}</strong>
            </div>

            <main className="product-details-container">

                <div className="product-details-gallery">

                    <div className="product-details-image">

                        {discount > 0 && (
                            <span className="details-discount-badge">
                                {discount}% OFF
                            </span>
                        )}

                        {product.imageUrl && !imageError ? (
                            <img
                                src={product.imageUrl}
                                alt={product.name}
                                onError={() => setImageError(true)}
                            />
                        ) : (
                            <div className="no-product-image">
                                📦
                                <span>Image Not Available</span>
                            </div>
                        )}

                    </div>

                    <div className="image-caption">
                        <span>✓ Genuine Product Information</span>
                        <span>✓ Quality Shopping Experience</span>
                    </div>

                </div>

                <div className="product-details-info">

                    <p className="product-brand">
                        {product.brand || 'MyShopingCart'}
                    </p>

                    <h1>{product.name}</h1>

                    <p className="product-description">
                        {product.description || 'No description available.'}
                    </p>

                    <div className="details-rating">
                        <span>★</span>
                        <span>Product Details</span>
                    </div>

                    <div className="details-price-section">

                        <div className="details-price-row">

                            <span className="current-price">
                                ₹{discountedPrice.toLocaleString('en-IN', {
                                maximumFractionDigits: 2
                            })}
                            </span>

                            {discount > 0 && (
                                <span className="original-price">
                                    ₹{originalPrice.toLocaleString('en-IN')}
                                </span>
                            )}

                        </div>

                        {discount > 0 && (
                            <div className="details-discount-info">

                                <span className="discount-label">
                                    {discount}% OFF
                                </span>

                                <span className="saving-label">
                                    You save ₹{savings.toLocaleString('en-IN', {
                                    maximumFractionDigits: 2
                                })}
                                </span>

                            </div>
                        )}

                        <p className="tax-info">
                            Inclusive of applicable taxes
                        </p>

                    </div>

                    {/* VARIANT SELECTION */}

                    {variantLoading ? (
                        <div className="variant-loading">
                            Loading available options...
                        </div>
                    ) : variants.length > 0 ? (

                        <div className="variant-selection-section">

                            <h3>Select Product Option</h3>

                            <div className="variant-options">

                                {variants.map(variant => (

                                    <button
                                        key={variant.id}
                                        type="button"
                                        className={`variant-option ${
                                            selectedVariant?.id === variant.id
                                                ? 'selected'
                                                : ''
                                        }`}
                                        disabled={Number(variant.stockQuantity) <= 0}
                                        onClick={() => handleVariantSelection(variant)}
                                    >

                                        <strong>
                                            {variant.sizeValue || 'Standard'}
                                        </strong>

                                        {variant.colorName && (
                                            <span>{variant.colorName}</span>
                                        )}

                                        {variant.stockQuantity > 0 ? (
                                            <small>
                                                Stock: {variant.stockQuantity}
                                            </small>
                                        ) : (
                                            <small>Out of Stock</small>
                                        )}

                                    </button>

                                ))}

                            </div>

                            {selectedVariant && (
                                <div className="selected-variant-info">
                                    <p>
                                        <strong>Selected:</strong>{' '}
                                        {selectedVariant.sizeValue || 'Standard'}
                                        {selectedVariant.colorName
                                            ? ` - ${selectedVariant.colorName}`
                                            : ''}
                                    </p>

                                    <p>
                                        <strong>SKU:</strong>{' '}
                                        {selectedVariant.sku}
                                    </p>
                                </div>
                            )}

                        </div>

                    ) : (
                        <div className="variant-loading">
                            Standard product option
                        </div>
                    )}

                    {/* STOCK */}

                    <div className={`stock-status ${
                        inStock ? 'in-stock' : 'out-of-stock'
                    }`}>
                        {inStock
                            ? `✓ In Stock (${availableStock} available)`
                            : '✕ Currently Out of Stock'}
                    </div>

                    {/* QUANTITY */}

                    <div className="quantity-section">

                        <label>Quantity:</label>

                        <div className="quantity-control">

                            <button
                                disabled={quantity <= 1}
                                onClick={() =>
                                    setQuantity(previous =>
                                        Math.max(1, previous - 1)
                                    )
                                }
                            >
                                −
                            </button>

                            <span>{quantity}</span>

                            <button
                                disabled={!inStock || quantity >= availableStock}
                                onClick={() =>
                                    setQuantity(previous => previous + 1)
                                }
                            >
                                +
                            </button>

                        </div>

                    </div>

                    {/* ACTION BUTTONS */}

                    <div className="product-action-buttons">

                        <button
                            className="add-cart-btn"
                            disabled={!inStock || addingToCart || variantLoading}
                            onClick={() => handleAddToCart(false)}
                        >
                            {addingToCart ? 'Please Wait...' : '🛒 Add to Cart'}
                        </button>

                        <button
                            className="buy-now-btn"
                            disabled={!inStock || addingToCart || variantLoading}
                            onClick={() => handleAddToCart(true)}
                        >
                            {addingToCart ? 'Please Wait...' : '⚡ Buy Now'}
                        </button>

                    </div>

                    <div className="product-service-info">

                        <div className="service-item">
                            <span>🚚</span>
                            <div>
                                <strong>Delivery Information</strong>
                                <small>
                                    Delivery options will be confirmed during checkout.
                                </small>
                            </div>
                        </div>

                        <div className="service-item">
                            <span>🔒</span>
                            <div>
                                <strong>Secure Shopping</strong>
                                <small>Safe shopping experience.</small>
                            </div>
                        </div>

                        <div className="service-item">
                            <span>📦</span>
                            <div>
                                <strong>Product Availability</strong>
                                <small>
                                    {inStock
                                        ? 'This product is currently available.'
                                        : 'This product is currently unavailable.'}
                                </small>
                            </div>
                        </div>

                    </div>

                </div>

            </main>

            <section className="details-extra-section">

                <h2>Product Information</h2>

                <div className="extra-info-card">

                    <div>
                        <span>Product Name</span>
                        <strong>{product.name}</strong>
                    </div>

                    <div>
                        <span>Brand</span>
                        <strong>{product.brand || 'Not specified'}</strong>
                    </div>

                    <div>
                        <span>Category</span>
                        <strong>{product.categoryName || 'Not specified'}</strong>
                    </div>

                    <div>
                        <span>Availability</span>
                        <strong>{inStock ? 'In Stock' : 'Out of Stock'}</strong>
                    </div>

                </div>

            </section>

            <footer className="details-footer">
                <h2>MyShopingCart</h2>
                <p>Your one-stop destination for everyday shopping.</p>
                <p>© 2026 MyShopingCart. All rights reserved.</p>
            </footer>

        </div>
    )
}

export default ProductDetails
