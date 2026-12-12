
import { useState } from 'react';
import LoginBranding from '../components/LoginBranding';
import LoginForm from '../components/LoginForm';
import SignupForm from '../components/SignupForm';
import TrustAndSafety from '../components/TrustAndSafety';

function LoginPage() {
    const [showSignUp, setShowSignUp] = useState(false);
    const [googleAccount, setGoogleAccount] = useState(null);

    return (
        <main className="grid min-h-screen bg-[#f7f5f3] md:grid-cols-2">
            <LoginBranding />

            <section className="flex items-center justify-center px-5 py-8 sm:px-8 md:px-10 lg:px-12">
                <div className="w-full max-w-[552px] rounded-[20px] bg-white px-7 py-9 shadow-[0_12px_28px_rgba(0,0,0,0.16)] sm:px-10 sm:py-11 lg:px-[67px] lg:pt-[43px] lg:pb-[27px]">
                    {googleAccount && (
                        <p role="status" className="mb-5 rounded-lg bg-green-50 p-3 text-center text-sm text-green-800">
                            Google account connected: {googleAccount.name || googleAccount.email}
                        </p>
                    )}
                    {showSignUp ? (
                        <SignupForm
                            onSignIn={() => setShowSignUp(false)}
                            onGoogleSuccess={setGoogleAccount}
                        />
                    ) : (
                        <LoginForm
                            onSignUp={() => setShowSignUp(true)}
                            onGoogleSuccess={setGoogleAccount}
                        />
                    )}
                    <TrustAndSafety />
                </div>
            </section>
        </main>
    );
}

export default LoginPage;