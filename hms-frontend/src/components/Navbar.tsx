import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <nav className="navbar">
            <div className="navbar-brand">HMS</div>

            <div className="navbar-links">
                <Link to="/patients">Patients</Link>
                <Link to="/doctors">Doctors</Link>
                <Link to="/appointments">Appointments</Link>
                {(user?.role === 'ADMIN' || user?.role === 'DOCTOR') && (
                    <Link to="/bills">Billing</Link>
                )}
            </div>

            <div className="navbar-user">
        <span className="navbar-username">
          {user?.username} <span className="navbar-role">({user?.role})</span>
        </span>
                <button onClick={handleLogout} className="navbar-logout">
                    Logout
                </button>
            </div>
        </nav>
    );
}