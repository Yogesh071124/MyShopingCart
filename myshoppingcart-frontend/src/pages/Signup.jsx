
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './Signup.css'

function Signup() {
    const navigate = useNavigate()

    const [formData, setFormData] = useState({
        fullName: '',
        email: '',
        mobileNumber: '',
        password: '',
        confirmPassword: ''
    })

    const [showPassword, setShowPassword] = useState(false)
    const [showConfirmPassword, setShowConfirmPassword] = useState(false)
    const [message, setMessage] = useState('')
    const [loading, setLoading] = useState(false)

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        })
    }

    const handleSubmit = async (e) => {
        e.preventDefault()
        setMessage('')

        if (formData.password !== formData.confirmPassword) {
            setMessage('Passwords do not match!')
            return
        }

        setLoading(true)

        try {
            const response = await fetch(
                'http://localhost:8080/api/users/register',
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        fullName: formData.fullName,
                        email: formData.email,
                        mobileNumber: formData.mobileNumber,
                        password: formData.password
                    })
                }
            )

            const data = await response.json()

            if (!response.ok) {
                throw new Error(
                    typeof data === 'string'
                        ? data
                        : data.message || 'Registration failed!'
                )
            }

            setMessage('Account created successfully! Please login.')

            setTimeout(() => {
                navigate('/login')
            }, 1500)

        } catch (error) {
            setMessage(error.message || 'Something went wrong!')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="signup-card">

            <div className="auth-card-heading">
                <div className="auth-icon">✨</div>
                <h2>Create Account</h2>
                <p>Join MyShopingCart today!</p>
            </div>

            <form onSubmit={handleSubmit}>

                <label>Full Name</label>
                <input
                    type="text"
                    name="fullName"
                    placeholder="Enter your full name"
                    value={formData.fullName}
                    onChange={handleChange}
                    required
                />

                <label>Email Address</label>
                <input
                    type="email"
                    name="email"
                    placeholder="Enter your email"
                    value={formData.email}
                    onChange={handleChange}
                    required
                />

                <label>Mobile Number</label>
                <input
                    type="tel"
                    name="mobileNumber"
                    placeholder="Enter 10 digit mobile number"
                    value={formData.mobileNumber}
                    onChange={handleChange}
                    maxLength={10}
                    pattern="[0-9]{10}"
                    required
                />

                <label>Password</label>
                <div className="signup-password-box">
                    <input
                        type={showPassword ? 'text' : 'password'}
                        name="password"
                        placeholder="Create password"
                        value={formData.password}
                        onChange={handleChange}
                        required
                    />
                    <button
                        type="button"
                        onClick={() => setShowPassword(!showPassword)}
                    >
                        {showPassword ? 'Hide' : 'Show'}
                    </button>
                </div>

                <label>Confirm Password</label>
                <div className="signup-password-box">
                    <input
                        type={showConfirmPassword ? 'text' : 'password'}
                        name="confirmPassword"
                        placeholder="Confirm password"
                        value={formData.confirmPassword}
                        onChange={handleChange}
                        required
                    />
                    <button
                        type="button"
                        onClick={() =>
                            setShowConfirmPassword(!showConfirmPassword)
                        }
                    >
                        {showConfirmPassword ? 'Hide' : 'Show'}
                    </button>
                </div>

                <label className="signup-terms">
                    <input type="checkbox" required />
                    I agree to Terms & Conditions
                </label>

                {message && <p>{message}</p>}

                <button
                    type="submit"
                    className="signup-submit"
                    disabled={loading}
                >
                    {loading ? 'Creating Account...' : 'Create Account'}
                </button>

            </form>
        </div>
    )
}

export default Signup
