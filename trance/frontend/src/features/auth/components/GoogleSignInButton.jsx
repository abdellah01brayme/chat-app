import { useEffect, useState } from 'react';

const GOOGLE_IDENTITY_SCRIPT = 'https://accounts.google.com/gsi/client';
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

function GoogleSignInButton({ onSuccess }) {
    const [error, setError] = useState('');
    const [isLoading, setIsLoading] = useState(false);

    useEffect(() => {
        if (!GOOGLE_CLIENT_ID) {
            return undefined;
        }

        let script = document.getElementById('google-identity-services');
        const handleLoad = () => setError('');
        const handleError = () => {
            setError('Could not load Google sign-in. Check your connection and try again.');
        };

        if (window.google?.accounts?.oauth2) {
            return undefined;
        }

        if (!script) {
            script = document.createElement('script');
            script.id = 'google-identity-services';
            script.src = GOOGLE_IDENTITY_SCRIPT;
            script.async = true;
            script.defer = true;
        }

        script.addEventListener('load', handleLoad);
        script.addEventListener('error', handleError);
        if (!script.isConnected) {
            document.head.appendChild(script);
        }

        return () => {
            script.removeEventListener('load', handleLoad);
            script.removeEventListener('error', handleError);
        };
    }, []);

    function handleClick() {
        setError('');

        if (!GOOGLE_CLIENT_ID) {
            setError('Add VITE_GOOGLE_CLIENT_ID to .env.local to enable Google sign-in.');
            return;
        }

        const googleIdentity = window.google?.accounts?.oauth2;
        if (!googleIdentity) {
            setError('Google sign-in is still loading. Please try again.');
            return;
        }

        setIsLoading(true);
        try {
            const tokenClient = googleIdentity.initTokenClient({
                client_id: GOOGLE_CLIENT_ID,
                scope: 'openid email profile',
                callback: async (tokenResponse) => {
                    if (tokenResponse.error || !tokenResponse.access_token) {
                        setError(tokenResponse.error_description || 'Google sign-in was not completed.');
                        setIsLoading(false);
                        return;
                    }

                    try {
                        const response = await fetch('https://www.googleapis.com/oauth2/v3/userinfo', {
                            headers: {
                                Authorization: `Bearer ${tokenResponse.access_token}`,
                            },
                        });

                        if (!response.ok) {
                            throw new Error('Google could not verify the selected account.');
                        }

                        onSuccess(await response.json());
                    } catch (requestError) {
                        setError(requestError.message || 'Unable to retrieve your Google account.');
                    } finally {
                        setIsLoading(false);
                    }
                },
                error_callback: (oauthError) => {
                    setError(oauthError.message || 'Unable to open the Google sign-in window.');
                    setIsLoading(false);
                },
            });

            tokenClient.requestAccessToken({ prompt: 'select_account' });
        } catch (requestError) {
            setError(requestError.message || 'Unable to start Google sign-in.');
            setIsLoading(false);
        }
    }

    return (
        <div>
            <button
                type="button"
                onClick={handleClick}
                disabled={isLoading}
                className="mt-7 flex h-[55px] w-full items-center justify-center gap-3 rounded-[10px] border-2 border-[#4b80b8] bg-white text-[18px] font-medium text-[#4779b1] transition-colors hover:bg-blue-50 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#4b80b8] disabled:cursor-wait disabled:opacity-70"
            >
                <svg aria-hidden="true" viewBox="0 0 48 48" className="h-7 w-7">
                    <path fill="#EA4335" d="M24 9.5c3.5 0 6.6 1.2 9 3.5l6.7-6.7C35.6 2.4 30.3 0 24 0 14.6 0 6.5 5.4 2.6 13.3l7.8 6.1C12.3 13.6 17.7 9.5 24 9.5Z" transform="translate(0 5)" />
                    <path fill="#4285F4" d="M46.1 24.5c0-1.6-.1-3.2-.4-4.7H24v8.9h12.4c-.5 2.9-2.2 5.4-4.7 7.1l7.6 5.9c4.4-4.1 6.8-10.1 6.8-17.2Z" />
                    <path fill="#FBBC05" d="M10.4 28.6a14.5 14.5 0 0 1 0-9.2l-7.8-6.1a24 24 0 0 0 0 21.4l7.8-6.1Z" />
                    <path fill="#34A853" d="M24 48c6.5 0 12-2.1 16-5.8l-7.6-5.9c-2.1 1.4-4.8 2.2-8.4 2.2-6.3 0-11.7-4.1-13.6-9.9l-7.8 6.1C6.5 42.6 14.6 48 24 48Z" />
                </svg>
                {isLoading ? 'Connecting to Google…' : 'Continue with Google'}
            </button>
            {error && (
                <p role="alert" className="mt-2 text-sm text-red-700">
                    {error}
                </p>
            )}
        </div>
    );
}

export default GoogleSignInButton;
