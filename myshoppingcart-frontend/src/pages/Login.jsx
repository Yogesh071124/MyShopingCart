
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import './Login.css'

function Login() {
    const navigate = useNavigate()

    const [showPassword, setShowPassword] = useState(false)
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [message, setMessage] = useState('')
    const [loading, setLoading] = useState(false)

    const handleLogin = async (e) => {
        e.preventDefault()
        setMessage('')
        setLoading(true)

        try {
            const response = await fetch(
                'http://localhost:8080/api/users/login',
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        email: email,
                        password: password
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {
                throw new Error(
                    data.message || 'Invalid email or password'
                )
            }

            // Store logged-in user details
            localStorage.setItem('loggedInUser', JSON.stringify(data))

            setMessage('Login successful!')

            // Open shopping homepage
            navigate('/home')

        } catch (error) {
            setMessage(error.message || 'Login failed!')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="login-card">

            <div className="auth-card-heading">
                <div className="auth-icon">👋</div>
                <h2>Welcome Back!</h2>
                <p>Login to your account</p>
            </div>

            <form onSubmit={handleLogin}>

                <label>Email</label>
                <input
                    type="email"
                    placeholder="Enter your registered email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    required
                />

                <label>Password</label>

                <div className="password-box">
                    <input
                        type={showPassword ? 'text' : 'password'}
                        placeholder="Enter your password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                    />

                    <button
                        type="button"
                        onClick={() => setShowPassword(!showPassword)}
                    >
                        {showPassword ? 'Hide' : 'Show'}
                    </button>
                </div>

                <div className="login-options">
                    <label className="remember">
                        <input type="checkbox" />
                        Remember me
                    </label>

                    <Link to="/forgot-password">
                        Forgot Password?
                    </Link>
                </div>

                {message && (
                    <p role="alert">{message}</p>
                )}

                <button
                    type="submit"
                    className="login-submit"
                    disabled={loading}
                >
                    {loading ? 'Logging in...' : 'Login'}
                </button>

            </form>

            <div className="create-account-section">
                <p>Don't have an account?</p>

                <Link to="/signup" className="create-account-button">
                    Create New Account
                </Link>
            </div>

            <p className="auth-note">
                Secure shopping experience with MyShopingCart.
            </p>

        </div>
    )
}

export default Login
