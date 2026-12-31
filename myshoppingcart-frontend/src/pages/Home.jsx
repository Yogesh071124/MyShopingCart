
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './Home.css'

function Home() {
    const navigate = useNavigate()

    const [products, setProducts] = useState([])
    const [categories, setCategories] = useState([])
    const [search, setSearch] = useState('')
    const [loading, setLoading] = useState(true)
    const [selectedCategory, setSelectedCategory] = useState(null)
    const [wishlist, setWishlist] = useState([])

    const user = JSON.parse(
        localStorage.getItem('loggedInUser') || 'null'
    )

    useEffect(() => {
        fetch('http://localhost:8080/api/products/active')
            .then(response => {
                if (!response.ok) {
                    throw new Error('Products unavailable')
                }
                return response.json()
            })
            .then(data => {
                setProducts(Array.isArray(data) ? data : data.content || [])
            })
            .catch(error => console.error('Product Error:', error))
            .finally(() => setLoading(false))

        fetch('http://localhost:8080/api/categories/active')
            .then(response => {
                if (!response.ok) {
                    throw new Error('Categories unavailable')
                }
                return response.json()
            })
            .then(data => {
                setCategories(Array.isArray(data) ? data : [])
            })
            .catch(error => console.error('Category Error:', error))
    }, [])

    const handleLogout = () => {
        localStorage.removeItem('loggedInUser')
        navigate('/login')
    }

    const handleAddToCart = async (productId) => {
        if (!user?.id) {
            alert('Please login first')
            navigate('/login')
            return
        }

        try {
            const response = await fetch(
                `http://localhost:8080/api/cart/${user.id}/add`,
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        productId: productId,
                        quantity: 1
                    })
                }
            )

            if (!response.ok) {
                const message = await response.text()
                throw new Error(message || 'Unable to add product to cart')
            }

            alert('Product added to cart successfully!')
        } catch (error) {
            console.error(error)
            alert(error.message)
        }
    }

    const handleViewDetails = (productId) => {
        navigate(`/product/${productId}`)
    }

    const handleCategoryClick = (categoryId) => {
        setSelectedCategory(categoryId)

        document.getElementById('products')
            ?.scrollIntoView({ behavior: 'smooth' })
    }

    const toggleWishlist = (productId) => {
        setWishlist(previous =>
            previous.includes(productId)
                ? previous.filter(id => id !== productId)
                : [...previous, productId]
        )
    }

    const selectedCategoryObject = categories.find(
        category => category.id === selectedCategory
    )

    const childCategoryIds = selectedCategoryObject
        ? categories
            .filter(category =>
                category.parentCategoryId === selectedCategory
            )
            .map(category => category.id)
        : []

    const categoryFilteredProducts = products.filter(product => {
        if (selectedCategory === null) {
            return true
        }

        const productCategoryId =
            product.category?.id ??
            product.categoryId ??
            product.category?.categoryId

        return (
            Number(productCategoryId) === Number(selectedCategory) ||
            childCategoryIds.includes(Number(productCategoryId))
        )
    })

    const filteredProducts = categoryFilteredProducts.filter(product =>
        product.name?.toLowerCase().includes(search.toLowerCase()) ||
        product.brand?.toLowerCase().includes(search.toLowerCase())
    )

    const selectedCategoryName = selectedCategoryObject?.name || 'All Products'

    const scrollToProducts = () => {
        document.getElementById('products')
            ?.scrollIntoView({ behavior: 'smooth' })
    }

    return (
        <div className="shop-page">

            {/* HEADER */}

            <header className="shop-header">

                <div
                    className="shop-logo"
                    onClick={() => navigate('/home')}
                    style={{ cursor: 'pointer' }}
                >
                    My<span>Shoping</span>Cart
                </div>

                <div className="shop-search">
                    <input
                        type="text"
                        placeholder="Search for products, brands and more..."
                        value={search}
                        onChange={e => setSearch(e.target.value)}
                    />
                    <button onClick={scrollToProducts}>🔍</button>
                </div>

                <div className="shop-actions">
                    <span>👤 {user?.fullName || 'Account'}</span>

                    <button onClick={handleLogout}>
                        Logout
                    </button>

                    <button onClick={() => navigate('/cart')}>
                        🛒 Cart
                    </button>
                </div>

            </header>

            {/* CATEGORY NAVIGATION */}

            <nav className="shop-categories">

                <span
                    onClick={() => handleCategoryClick(null)}
                    className={selectedCategory === null ? 'active-category' : ''}
                >
                    All Products
                </span>

                {categories.map(category => (
                    <span
                        key={category.id}
                        onClick={() => handleCategoryClick(category.id)}
                        className={
                            selectedCategory === category.id
                                ? 'active-category'
                                : ''
                        }
                    >
                        {category.name}
                    </span>
                ))}

            </nav>

            <main>

                {/* HERO BANNER */}

                <section className="shop-banner">

                    <div>
                        <p className="banner-tag">
                            WELCOME TO MYSHOPINGCART
                        </p>

                        <h1>
                            Everything You Love.
                            <br />
                            All in One Place.
                        </h1>

                        <p>
                            Discover amazing products at exciting prices.
                        </p>

                        <button onClick={scrollToProducts}>
                            Shop Now →
                        </button>
                    </div>

                    <div className="banner-emoji">
                        🛍️
                    </div>

                </section>

                {/* BENEFITS */}

                <section className="shop-benefits">

                    <div>
                        🚚 <b>Easy Shopping</b>
                        <small>Convenient ordering</small>
                    </div>

                    <div>
                        💳 <b>Secure Payments</b>
                        <small>Safe checkout experience</small>
                    </div>

                    <div>
                        ⭐ <b>Quality Products</b>
                        <small>Explore great choices</small>
                    </div>

                    <div>
                        📦 <b>Order Updates</b>
                        <small>Stay informed</small>
                    </div>

                </section>

                {/* PRODUCTS */}

                <section className="products-section" id="products">

                    <div className="section-heading">

                        <div>
                            <h2>{selectedCategoryName}</h2>
                            <p>Explore our latest collection</p>
                        </div>

                        <span>
                            {filteredProducts.length} Products
                        </span>

                    </div>

                    {loading ? (
                        <p className="product-message">
                            Loading products...
                        </p>
                    ) : filteredProducts.length === 0 ? (
                        <p className="product-message">
                            No products found in this category.
                        </p>
                    ) : (

                        <div className="product-grid">

                            {filteredProducts.map(product => {

                                const originalPrice = Number(product.price || 0)
                                const discount = Number(product.discountPercentage || 0)

                                const discountedPrice =
                                    originalPrice -
                                    (originalPrice * discount / 100)

                                const isWishlisted =
                                    wishlist.includes(product.id)

                                return (

                                    <article
                                        className="product-card"
                                        key={product.id}
                                    >

                                        {/* PRODUCT IMAGE */}

                                        <div
                                            className="product-image"
                                            onClick={() => handleViewDetails(product.id)}
                                        >

                                            {discount > 0 && (
                                                <span className="discount-badge">
                                                    {discount}% OFF
                                                </span>
                                            )}

                                            <button
                                                className={`wishlist-btn ${isWishlisted ? 'wishlisted' : ''}`}
                                                onClick={(event) => {
                                                    event.stopPropagation()
                                                    toggleWishlist(product.id)
                                                }}
                                                title="Add to Wishlist"
                                            >
                                                {isWishlisted ? '❤️' : '🤍'}
                                            </button>

                                            {product.imageUrl ? (
                                                <img
                                                    src={product.imageUrl}
                                                    alt={product.name}
                                                    onError={event => {
                                                        event.currentTarget.style.display = 'none'
                                                        event.currentTarget.parentElement.classList.add('image-fallback')
                                                    }}
                                                />
                                            ) : (
                                                <span className="image-placeholder">
                                                    🛍️
                                                </span>
                                            )}

                                        </div>

                                        {/* PRODUCT INFORMATION */}

                                        <div className="product-info">

                                            <p className="product-brand">
                                                {product.brand || 'MyShopingCart'}
                                            </p>

                                            <h3
                                                onClick={() => handleViewDetails(product.id)}
                                            >
                                                {product.name}
                                            </h3>

                                            <div className="product-price">

                                                <strong>
                                                    ₹{discountedPrice.toLocaleString('en-IN', {
                                                    maximumFractionDigits: 2
                                                })}
                                                </strong>

                                                {discount > 0 && (
                                                    <>
                                                        <del>
                                                            ₹{originalPrice.toLocaleString('en-IN')}
                                                        </del>

                                                        <span className="saved-price">
                                                            Save ₹{(originalPrice - discountedPrice).toLocaleString('en-IN')}
                                                        </span>
                                                    </>
                                                )}

                                            </div>

                                            <div className="product-stock">
                                                {product.stockQuantity > 0
                                                    ? '✓ In Stock'
                                                    : 'Out of Stock'}
                                            </div>

                                            <button
                                                className="view-details-btn"
                                                onClick={() => handleViewDetails(product.id)}
                                            >
                                                View Details
                                            </button>

                                            <button
                                                className="add-cart-btn"
                                                disabled={!product.stockQuantity}
                                                onClick={() => handleAddToCart(product.id)}
                                            >
                                                🛒 Add to Cart
                                            </button>

                                        </div>

                                    </article>

                                )
                            })}

                        </div>

                    )}

                </section>

            </main>

            {/* FOOTER */}

            <footer className="shop-footer">

                <h2>MyShopingCart</h2>

                <p>
                    Your one-stop destination for everyday shopping.
                </p>

                <p>
                    © 2026 MyShopingCart. All rights reserved.
                </p>

            </footer>

        </div>
    )
}

export default Home
