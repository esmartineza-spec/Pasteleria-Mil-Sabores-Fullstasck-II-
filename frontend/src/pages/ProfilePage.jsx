import { useEffect, useState } from 'react';
import { getMyOrdersApi } from '../services/api.js';
import { Link, Navigate } from 'react-router-dom';
import { getCurrentUser } from '../services/authRepository.js';


function formatPrice(value) {
    return new Intl.NumberFormat('es-CL', {
        style: 'currency',
        currency: 'CLP',
        maximumFractionDigits: 0,
    }).format(Number(value) || 0);
}

function formatDate(value) {
    if (!value) return 'Fecha no disponible';

    return new Intl.DateTimeFormat('es-CL', {
        dateStyle: 'medium',
        timeStyle: 'short',
    }).format(new Date(value));
}

export default function ProfilePage() {
    const user = getCurrentUser();
    const [orders, setOrders] = useState([]);
    const [ordersError, setOrdersError] = useState('');

    useEffect(() => {
        if (!user) return;
        getMyOrdersApi()
            .then(setOrders)
            .catch((error) => setOrdersError(error.message));
    }, []);


    if (!user) {
        return <Navigate to="/login" replace />;
    }



    return (
        <div className="profile-page">
            <h1 className="mb-4">Mi perfil</h1>

            <section className="card mb-4 profile-info">
                <div className="card-body">
                    <h2 className="h4">Mis datos</h2>
                    <p className="mb-1"><strong>Nombre:</strong> {user.nombre}</p>
                    <p className="mb-0"><strong>Correo:</strong> {user.email}</p>
                </div>
            </section>

            {ordersError && <p role="alert">{ordersError}</p>}
            <section className="profile-orders">
                <h2 className="h3 mb-3">Historial de compras</h2>

                {orders.length === 0 ? (
                    <p>Aún no tienes compras asociadas a esta cuenta.</p>
                ) : (
                    <div className="d-grid gap-3">
                        {orders.map((order) => (
                            <article className="card profile-order" key={order.code}>
                                <div className="card-body">
                                    <div className="d-flex flex-wrap justify-content-between gap-2">
                                        <h3 className="h5 mb-0">
                                            Pedido {order.code}
                                        </h3>
                                        <span>{formatDate(order.fechaCreacion)}</span>
                                    </div>

                                    <ul className="mt-3">
                                        {(order.detalles || []).map((item) => (
                                            <li key={item.productoId}>
                                                {item.nombreProductoitem.productoId} × {item.quantity}
                                            </li>
                                        ))}
                                    </ul>

                                    <p className="mb-0">
                                        <strong>Total: {formatPrice(order.total)}</strong>
                                    </p>
                                </div>
                            </article>
                        ))}
                    </div>
                )}
            </section>

            <Link className="btn btn-primary mt-4" to="/categorias">
                Volver a la tienda
            </Link>
        </div>
    );
}