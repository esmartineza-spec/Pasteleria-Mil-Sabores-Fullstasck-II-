import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
    calculateAge,
    listUsers,
    registerUser,
    saveAuthSession,
} from '../services/authRepository.js';
import { loginApi, registerApi } from '../services/api.js';

const initialForm = { nombre: '', email: '', password: '', fechaNacimiento: '', telefono: '', direccion: '' };

export default function AuthPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const isRegister = location.pathname === '/registro';
    const [form, setForm] = useState(initialForm);
    const [error, setError] = useState('');

    function handleChange(event) {
        const { name, value } = event.target;
        setForm((current) => ({ ...current, [name]: value }));
        setError('');
    }

    async function handleSubmit(event) {
        event.preventDefault();

        try {
            if (isRegister) {
                await registerApi(form);
            }

            const response = await loginApi(form.email, form.password);
            const email = response.email.toLowerCase();

            let localUser = listUsers().find(
                (user) => user.email.toLowerCase() === email
            );

            if (isRegister && !localUser) {
                localUser = registerUser(form);
            }

            const role = response.roles?.[0]?.toLowerCase() || 'cliente';
            const age = isRegister ? calculateAge(form.fechaNacimiento) : 0;

            const user = saveAuthSession(
                {
                    ...(localUser || {}),
                    nombre: response.nombre || (
                        isRegister
                            ? form.nombre.trim()
                            : localUser?.nombre || response.email
                    ),
                    email: response.email,
                    role,
                    ...(isRegister
                        ? {
                            fechaNacimiento: form.fechaNacimiento,
                            edad: age,
                            descuentoSenior: age >= 50,
                            esEstudianteDuoc: email.endsWith('@duocuc.cl'),
                            telefono: form.telefono.trim(),
                            direccion: form.direccion.trim(),
                        }
                        : {}),
                },
                response.token
            );

            navigate(user.role === 'admin' ? '/admin' : '/');
        } catch (submitError) {
            setError(submitError.message);
        }
    }

    return (
        <section className="row justify-content-center auth-page">
            <div className="col-12 col-md-8 col-lg-6 auth column">
                <div className="card auth-card">
                    <p className="auth-eyebrow">Pastelería Mil Sabores</p>
                    <h1 className="h2 auth-title">{isRegister ? 'Crear cuenta' : 'Iniciar sesión'}</h1>
                    <form className="auth-form" onSubmit={handleSubmit} noValidate>
                        {isRegister && <div className="mb-3">
                            <label htmlFor="auth-name" className="form-label">Nombre completo</label>
                            <input id="auth-name" name="nombre" value={form.nombre} onChange={handleChange} className="form-control auth-input" minLength="3" required />
                        </div>}
                        <div className="mb-3">
                            <label htmlFor="auth-email" className="form-label">Correo electrónico</label>
                            <input id="auth-email" name="email" type="email" value={form.email} onChange={handleChange} className="form-control auth-input" autoComplete="email" required />
                            {isRegister && form.email.toLowerCase().endsWith('@duocuc.cl') && <div className="form-text text-success">Correo Duoc detectado: se registrará tu beneficio de cumpleaños. El código DUOCUMPLE se aplica en la compra.</div>}
                        </div>
                        <div className="mb-3">
                            <label htmlFor="auth-password" className="form-label">Contraseña</label>
                            <input id="auth-password" name="password" type="password" value={form.password} onChange={handleChange} className="form-control auth-input" autoComplete={isRegister ? 'new-password' : 'current-password'} minLength="8" required />
                            {isRegister && <div className="form-text">Usa al menos 8 caracteres.</div>}
                        </div>
                        {isRegister && <>
                            <div className="mb-3">
                                <label htmlFor="auth-birthdate" className="form-label">Fecha de nacimiento</label>
                                <input id="auth-birthdate" name="fechaNacimiento" type="date" value={form.fechaNacimiento} onChange={handleChange} className="form-control auth-input" required />
                            </div>
                            <div className="mb-3">
                                <label htmlFor="auth-phone" className="form-label">Teléfono</label>
                                <input id="auth-phone" name="telefono" type="tel" value={form.telefono} onChange={handleChange} className="form-control auth-input" autoComplete="tel" required />
                            </div>
                            <div className="mb-3">
                                <label htmlFor="auth-address" className="form-label">Dirección</label>
                                <input id="auth-address" name="direccion" value={form.direccion} onChange={handleChange} className="form-control auth-input" autoComplete="street-address" required />
                            </div>
                        </>}
                        {error && <div className="alert alert-danger" role="alert">{error}</div>}
                        <button type="submit" className="btn btn-primary w-100">{isRegister ? 'Registrarme' : 'Ingresar'}</button>
                    </form>
                    <p className="auth-switch">
                        {isRegister ? '¿Ya tienes cuenta? ' : '¿Aún no tienes cuenta? '}
                        <Link to={isRegister ? '/login' : '/registro'}>{isRegister ? 'Inicia sesión' : 'Regístrate'}</Link>
                    </p>
                    {!isRegister && <div className="alert alert-info mt-4 mb-0">
                        <strong>Acceso de demostración para la presentación</strong><br />
                        Correo: admin@milsabores.cl<br />Contraseña: Admin123!
                    </div>}
                </div>
            </div>
        </section>
    );
}