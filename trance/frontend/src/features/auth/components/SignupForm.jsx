import { useState } from 'react';
import AuthBrand from './AuthBrand';
import GoogleSignInButton from './GoogleSignInButton';

function SignupForm({ onSignIn, onGoogleSuccess }) {
    const [message, setMessage] = useState('');

    function handleSubmit(event) {
        event.preventDefault();
        setMessage('Email sign-up is not connected to an account service yet.');
    }

    return (
        <div>
            <AuthBrand />

            <h1 className="mt-6 mb-4 text-center font-serif text-[26px] font-medium leading-tight text-[#303030]">
                Create your PawLove account
            </h1>

            <GoogleSignInButton onSuccess={onGoogleSuccess} />

            <div className="my-5 flex items-center gap-3 text-[16px] text-[#777]">
                <span className="h-px flex-1 bg-[#dedbd8]" />
                <span className="whitespace-nowrap">or sign up with email</span>
                <span className="h-px flex-1 bg-[#dedbd8]" />
            </div>

            <form onSubmit={handleSubmit}>
                <label htmlFor="signup-name" className="mb-2 block text-[16px] text-[#202020]">
                    Full Name
                </label>
                <input
                    id="signup-name"
                    name="name"
                    type="text"
                    autoComplete="name"
                    placeholder="Your name"
                    required
                    className="mb-4 h-[50px] w-full rounded-[10px] border-2 border-[#333] bg-white px-3.5 text-[18px] text-[#303030] outline-none placeholder:text-[#777] focus:border-[#4b80b8] focus:ring-2 focus:ring-blue-100"
                />

                <label htmlFor="signup-email" className="mb-2 block text-[16px] text-[#202020]">
                    Email Address
                </label>
                <input
                    id="signup-email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    placeholder="e.g., yourname@email.com"
                    required
                    className="mb-4 h-[50px] w-full rounded-[10px] border-2 border-[#333] bg-white px-3.5 text-[18px] text-[#303030] outline-none placeholder:text-[#777] focus:border-[#4b80b8] focus:ring-2 focus:ring-blue-100"
                />

                <label htmlFor="signup-password" className="mb-2 block text-[16px] text-[#202020]">
                    Password
                </label>
                <input
                    id="signup-password"
                    name="password"
                    type="password"
                    autoComplete="new-password"
                    minLength={8}
                    placeholder="At least 8 characters"
                    required
                    className="h-[50px] w-full rounded-[10px] border-2 border-[#333] bg-white px-3.5 text-[18px] text-[#303030] outline-none placeholder:text-[#777] focus:border-[#4b80b8] focus:ring-2 focus:ring-blue-100"
                />

                <button
                    type="submit"
                    className="mt-5 h-[50px] w-full rounded-full bg-gradient-to-r from-[#f29a71] to-[#f28b5d] text-[18px] font-semibold text-white shadow-[0_5px_12px_rgba(226,133,91,0.3)] transition hover:brightness-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#d9744d]"
                >
                    Create Account
                </button>
            </form>
            {message && (
                <p role="status" className="mt-3 text-center text-sm text-[#73524d]">
                    {message}
                </p>
            )}

            <p className="mt-5 text-center text-[16px] text-[#666]">
                Already have an account?{' '}
                <button
                    type="button"
                    onClick={onSignIn}
                    className="text-[#333] underline underline-offset-2 hover:text-[#b96f4d]"
                >
                    Sign In
                </button>
            </p>
        </div>
    );
}

export default SignupForm;
