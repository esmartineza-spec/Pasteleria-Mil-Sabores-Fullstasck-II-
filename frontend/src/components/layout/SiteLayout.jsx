import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { getCurrentUser, logoutUser } from '../../services/authRepository.js';
import { getCart, subscribeCart} from "../../services/cartRepository.js";
import { useNavigate } from 'react-router-dom';

const publicLinks = [
    { to: '/', label: 'Inicio', end: true },
    { to: '/categorias', label: 'Categorías' },
    { to: '/ofertas', label: 'Ofertas' },
    { to: '/nosotros', label: 'Nosotros' },
    { to: '/blogs', label: 'Blog' },
    { to: '/contacto', label: 'Contacto' },
    { to: '/pedido', label: 'Seguimiento' },
    { to: '/carrito', label: 'Carrito' },

];

export default function SiteLayout() {
    const [user, setUser] = useState(() => getCurrentUser());
    const [menuOpen, setMenuOpen] = useState(false);
    const navigate = useNavigate();
    const location = useLocation();
    const [cartCount, setCartCount] = useState(() =>
        getCart().reduce((total, item) => total + item.quantity, 0)
    );

    useEffect(() => {
        const refreshUser = () => setUser(getCurrentUser());

        const refreshCartCount = () => {
            const count = getCart().reduce(
                (total, item) => total + item.quantity,
                0
            );
            setCartCount(count);
        };

        window.addEventListener('mil-sabores:auth-changed', refreshUser);
        window.addEventListener('storage', refreshUser);

        const unsubscribeCart = subscribeCart(refreshCartCount);

        return () => {
            window.removeEventListener('mil-sabores:auth-changed', refreshUser);
            window.removeEventListener('storage', refreshUser);
            unsubscribeCart();
        };
    }, []);

    const accountLinks = user?.role === 'admin'
        ? [
            { to: '/admin', label: 'Administración' },
            { to: '/perfil', label: 'Mi perfil' },
        ]
        : user
            ? [{ to: '/perfil', label: 'Mi perfil' }]
            : [
                { to: '/login', label: 'Iniciar sesión' },
                { to: '/registro', label: 'Registrarse' },
            ];
    const role = String(user?.role || '').toLowerCase();

    const navLinks = role === 'vendedor'
        ? [
            { to: '/categorias', label: 'Productos' },
            { to: '/admin/pedidos', label: 'Pedidos' },
        ]
        : publicLinks;

    function closeMenu() {
        setMenuOpen(false);
    }

    if (location.pathname.startsWith('/admin')) {
        const adminLinks = role === 'vendedor'
            ? [{ to: '/categorias', label: 'Catálogo' }, { to: '/admin/pedidos', label: 'Pedidos' }]
            : [
                { to: '/admin', label: 'Resumen', end: true },
                { to: '/admin/productos', label: 'Productos' },
                { to: '/admin/productos/criticos', label: 'Stock crítico' },
                { to: '/admin/pedidos', label: 'Pedidos' },
                { to: '/admin/categorias', label: 'Categorías' },
                { to: '/admin/usuarios', label: 'Usuarios' },
                { to: '/admin/reportes', label: 'Reportes' },
            ];
        return (
            <div className="admin-shell">
                <aside className={menuOpen ? 'admin-sidebar is-open' : 'admin-sidebar'}>
                    <NavLink to={role === 'vendedor' ? '/categorias' : '/admin'} className="admin-brand" onClick={closeMenu}>✦ <span>Mil Sabores<small>Administración</small></span></NavLink>
                    <nav className="admin-navigation" aria-label="Menú administrativo">
                        {adminLinks.map((link) => <NavLink key={link.to} to={link.to} end={link.end} onClick={closeMenu}>{link.label}</NavLink>)}
                    </nav>
                    <NavLink to="/categorias" className="admin-back-link" onClick={closeMenu}>Volver a la tienda</NavLink>
                </aside>
                <div className="admin-main">
                    <header className="admin-topbar">
                        <button type="button" className="admin-menu-toggle" aria-label="Abrir menú" aria-expanded={menuOpen} onClick={() => setMenuOpen(!menuOpen)}>☰</button>
                        <div><strong>Panel administrativo</strong><span>Hola, {user?.nombre || user?.email || 'Usuario'}</span></div>
                        <button type="button" className="admin-logout" onClick={() => { logoutUser(); navigate('/login', { replace: true }); }}>Cerrar sesión</button>
                    </header>
                    <main className="admin-content"><Outlet /></main>
                </div>
            </div>
        );
    }

    return (
        <div className="site-layout">
            <div className="announcement-bar">
                <div className="container announcement-content">
                    <span>Pastelería Mil Sabores</span>
                    <span>Un dulce momento para compartir</span>
                </div>
            </div>

            <header className="site-header">
                <div className="container">
                    <div className="site-header-inner">
                        <NavLink
                            to="/"
                            end
                            className="site-logo"
                            onClick={closeMenu}
                        >
                            <span aria-hidden="true">✦</span>
                            <span>Mil Sabores</span>
                            <span className="site-logo-badge">50 años</span>
                        </NavLink>

                        <button
                            type="button"
                            className="menu-toggle"
                            aria-label={menuOpen ? 'Cerrar menú' : 'Abrir menú'}
                            aria-expanded={menuOpen}
                            onClick={() => setMenuOpen(!menuOpen)}
                        >
                            {menuOpen ? '×' : '☰'}
                        </button>

                        <nav
                            className={`site-nav ${menuOpen ? 'is-open' : ''}`}
                            aria-label="Navegación principal"
                        >
                            <div className="site-nav-links">
                                {navLinks.map(({ to, label, end }) => (
                                    <NavLink
                                        key={to}
                                        to={to}
                                        end={end}
                                        onClick={closeMenu}
                                        className={({ isActive }) =>
                                            `site-nav-link${isActive ? ' active' : ''}`
                                        }>
                                        {label}
                                        {to === '/carrito' && (
                                            <span className="cart-count"
                                                  aria-label={`${cartCount} unidades en el carrito`}>{cartCount}
                                            </span>
                                        )}
                                    </NavLink>
                                ))}
                            </div>

                            <div className="site-account-links">
                                {accountLinks.map(({ to, label }) => (
                                    <NavLink
                                        key={to}
                                        to={to}
                                        onClick={closeMenu}
                                        className={({ isActive }) =>
                                            `site-account-link${isActive ? ' active' : ''}`
                                        }
                                    >
                                        {label}
                                    </NavLink>
                                ))}

                                {user && (
                                    <>
                                        <span className="site-greeting">
                                            Hola, {user.nombre.split(' ')[0]}
                                        </span>
                                        <button
                                            type="button"
                                            className="site-logout-button"
                                            onClick={() => {
                                                logoutUser();
                                                closeMenu();
                                                navigate('/login', { replace: true });
                                            }}
                                        >
                                            Cerrar sesión
                                        </button>
                                    </>
                                )}
                            </div>
                        </nav>
                    </div>
                </div>
            </header>

            <main className="container py-4 site-main">
                <Outlet />
            </main>

            <footer className="site-footer">
                <div className="container">
                    <div className="site-footer-grid">
                        <div>
                            <h2 className="site-footer-title">Mil Sabores</h2>
                            <p>
                                Tortas y preparaciones para compartir en tus
                                momentos especiales.
                            </p>
                        </div>

                        <div>
                            <h2 className="site-footer-heading">Explora</h2>
                            <NavLink to="/categorias">Catálogo</NavLink>
                            <NavLink to="/ofertas">Ofertas</NavLink>
                            <NavLink to="/blogs">Blog</NavLink>
                        </div>

                        <div>
                            <h2 className="site-footer-heading">Ayuda</h2>
                            <NavLink to="/contacto">Contacto</NavLink>
                            <NavLink to="/pedido">Seguimiento de pedido</NavLink>
                            <NavLink to="/nosotros">Nosotros</NavLink>
                        </div>
                    </div>

                    <div className="site-footer-bottom">
                        Pastelería Mil Sabores · Proyecto Full Stack 2
                    </div>
                </div>
            </footer>
        </div>
    );
}