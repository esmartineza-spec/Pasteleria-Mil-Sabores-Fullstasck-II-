import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import SiteLayout from './components/layout/SiteLayout.jsx';
import PlaceholderPage from './pages/PlaceholderPage.jsx';
import CategoriesPage from './pages/CategoriesPage.jsx';
import ProductDetailPage from './pages/ProductDetailPage.jsx';
import CartPage from './pages/CartPage.jsx';
import CheckoutPage from './pages/CheckoutPage.jsx';
import OrderSuccessPage from './pages/OrderSuccessPage.jsx';
import AdminPage from './pages/AdminPage.jsx';
import AuthPage from './pages/AuthPage.jsx';
import { getCurrentUser, isAdmin } from './services/authRepository.js';
import ProfilePage from './pages/ProfilePage.jsx';
import OffersPage from './pages/OffersPage.jsx';
import PaymentErrorPage from './pages/PaymentErrorPage.jsx';
import AboutPage from './pages/AboutPage.jsx';
import ContactPage from './pages/ContactPage.jsx';
import BlogsPage from './pages/BlogsPage.jsx';
import BlogDetailPage from "./pages/BlogDetailPage.jsx";
import OrderTrackingPage from "./pages/OrderTrackingPage.jsx";
import CategoryDetailsPage from "./pages/CategoryDetailsPage.jsx";
import HomePage from "./pages/HomePage.jsx";
import AdminDashboardPage from "./pages/AdminDashboardPage.jsx";
import AdminOrdersPage from './pages/AdminOrdersPage.jsx';
import AdminCategoriesPage from './pages/AdminCategoriesPage.jsx';
import AdminUserPage from './pages/AdminUserPage.jsx';
import CriticalProductsPage from "./pages/CriticalProductsPage.jsx";
import AdminReportsPage from './pages/AdminReportsPage.jsx';


function AdminRoute({ children }) {
    return isAdmin() ? children : <Navigate to="/login" replace />;
}

function RoleRoute({ children, allowedRoles }) {
    const role = String(getCurrentUser()?.role || '').toUpperCase();

    return allowedRoles.includes(role)
        ? children
        : <Navigate to="/login" replace />;
}

function SellerAccessRoute({ children }) {
    const { pathname } = useLocation();
    const role = String(getCurrentUser()?.role || '').toUpperCase();

    const sellerCanAccess =
        pathname === '/categorias' ||
        pathname.startsWith('/productos/') ||
        pathname === '/admin/pedidos' ||
        pathname.startsWith('/admin/pedidos/');

    if (role === 'VENDEDOR' && !sellerCanAccess) {
        return <Navigate to="/categorias" replace />;
    }

    return children;
}

export default function App() {
    return (
        <Routes>
            <Route path="/"
                   element={
                <SellerAccessRoute>
                    <SiteLayout />
                </SellerAccessRoute>
            }>
                <Route index element={<HomePage />} />
                <Route path="productos/:id" element={<ProductDetailPage />} />
                <Route path="categorias" element={<CategoriesPage />} />
                <Route path="categorias/:id" element={<CategoryDetailsPage />} />
                <Route path="carrito" element={<CartPage />} />
                <Route path="checkout" element={<CheckoutPage />} />
                <Route path="compra/exito" element={<OrderSuccessPage />} />
                <Route path="login" element={<AuthPage />} />
                <Route path="registro" element={<AuthPage />} />
                <Route
                    path="admin"
                    element={
                        <AdminRoute>
                            <AdminDashboardPage />
                        </AdminRoute>
                    }
                />
                <Route
                    path="admin/reportes"
                    element={
                        <AdminRoute>
                            <AdminReportsPage />
                        </AdminRoute>
                    }
                />
                <Route
                    path="admin/productos"
                    element={
                        <AdminRoute>
                            <AdminPage />
                        </AdminRoute>
                    }
                />
                <Route
                    path="admin/productos/criticos"
                    element={
                        <AdminRoute>
                            <CriticalProductsPage />
                        </AdminRoute>
                    }
                />
                <Route
                    path="admin/pedidos"
                    element={
                        <RoleRoute allowedRoles={['ADMIN', 'VENDEDOR']}>
                            <AdminOrdersPage />
                        </RoleRoute>
                    }
                />
                <Route
                    path="admin/categorias"
                    element={
                        <AdminRoute>
                            <AdminCategoriesPage />
                        </AdminRoute>
                    }
                />
                <Route
                    path="admin/usuarios"
                    element={
                        <AdminRoute>
                            <AdminUserPage />
                        </AdminRoute>
                    }
                />
                <Route path="perfil" element={<ProfilePage />} />
                <Route path="ofertas" element={<OffersPage />} />
                <Route path="compra/error" element={<PaymentErrorPage />} />
                <Route path="nosotros" element={<AboutPage />} />
                <Route path="contacto" element={<ContactPage />} />
                <Route path="blogs" element={<BlogsPage />} />
                <Route path="blogs/:id" element={<BlogDetailPage />} />
                <Route path="pedido" element={<OrderTrackingPage />} />
            </Route>
        </Routes>
    );
}