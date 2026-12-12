import loginPageImage from '../../../data/images/PawLove-LoginPageImage.jpg';

function LoginBranding() {
    return (
        <section
            aria-label="PawLove community"
            className="hidden min-h-screen bg-cover bg-center md:block"
            style={{
                backgroundImage: `url(${loginPageImage})`,
            }}
        />
    );
}

export default LoginBranding;