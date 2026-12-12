import { useState } from 'react';
import AuthBrand from './AuthBrand';
import GoogleSignInButton from './GoogleSignInButton';

function LoginForm({ onSignUp, onGoogleSuccess }) {
    const [message, setMessage] = useState('');

    function handleSubmit(event) {
        event.preventDefault();
        setMessage('Email and password sign-in is not connected to an account service yet.');
    }

    return (
        <div>
            <AuthBrand />

            <h1 className="mt-6 mb-4 text-center font-serif text-[26px] font-medium leading-tight text-[#303030]">
                Welcome back to PawLove
            </h1>

            <GoogleSignInButton onSuccess={onGoogleSuccess} />

            <div className="my-5 flex items-center gap-3 text-[16px] text-[#777]">
                <span className="h-px flex-1 bg-[#dedbd8]" />
                <span className="whitespace-nowrap">or continue with email</span>
                <span className="h-px flex-1 bg-[#dedbd8]" />
            </div>

            <form onSubmit={handleSubmit}>
                <label htmlFor="email" className="mb-2 block text-[16px] text-[#202020]">
                    Email Address
                </label>
                <input
                    id="email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    placeholder="e.g., yourname@email.com"
                    required
                    className="mb-4 h-[50px] w-full rounded-[10px] border-2 border-[#333] bg-white px-3.5 text-[18px] text-[#303030] outline-none placeholder:text-[#777] focus:border-[#4b80b8] focus:ring-2 focus:ring-blue-100"
                />

                <label htmlFor="password" className="mb-2 block text-[16px] text-[#202020]">
                    Password
                </label>
                <input
                    id="password"
                    name="password"
                    type="password"
                    autoComplete="current-password"
                    placeholder="Enter your password"
                    required
                    className="h-[50px] w-full rounded-[10px] border-2 border-[#333] bg-white px-3.5 text-[18px] text-[#303030] outline-none placeholder:text-[#777] focus:border-[#4b80b8] focus:ring-2 focus:ring-blue-100"
                />

                <button
                    type="submit"
                    className="mt-5 h-[50px] w-full rounded-full bg-gradient-to-r from-[#f29a71] to-[#f28b5d] text-[18px] font-semibold text-white shadow-[0_5px_12px_rgba(226,133,91,0.3)] transition hover:brightness-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#d9744d]"
                >
                    Sign In
                </button>
            </form>
            {message && (
                <p role="status" className="mt-3 text-center text-sm text-[#73524d]">
                    {message}
                </p>
            )}

            <div className="mt-4 text-[16px] text-[#666]">
                <p>
                    First time here?{' '}
                    <button
                        type="button"
                        onClick={onSignUp}
                        className="text-[#333] underline underline-offset-2 hover:text-[#b96f4d]"
                    >
                        Sign Up
                    </button>
                </p>
            </div>
        </div>
    );
}

export default LoginForm;