const API_BASE_URL = 'http://localhost:8080/api/v1';

async function request(path, options = {}, retried = false) {
    let token = '';

    try {
        const session = JSON.parse(
            localStorage.getItem('usuario_mil_sabores_activo') || 'null'
        );
        token = session?.token || '';
    } catch {
        token = '';
    }
    const response = await fetch(`${API_BASE_URL}${path}`, {
        credentials: 'include',
        ...options,
        headers: {
            'Content-Type': 'application/json',
            ...options.headers,
            ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: options.body === undefined
            ? undefined
            : JSON.stringify(options.body),
    });

    if (response.status === 401 && token && !retried && !['/auth/login', '/auth/registro', '/auth/refresh', '/auth/logout'].includes(path)) {
        const refreshResponse = await fetch(`${API_BASE_URL}/auth/refresh`, {
            method: 'POST',
            credentials: 'include',
        });
        if (refreshResponse.ok) {
            const refreshed = await refreshResponse.json();
            try {
                const currentSession = JSON.parse(localStorage.getItem('usuario_mil_sabores_activo') || 'null');
                if (currentSession) {
                    localStorage.setItem('usuario_mil_sabores_activo', JSON.stringify({ ...currentSession, token: refreshed.token }));
                    return request(path, options, true);
                }
            } catch {
                localStorage.removeItem('usuario_mil_sabores_activo');
            }
        } else {
            localStorage.removeItem('usuario_mil_sabores_activo');
        }
    }

    const responseText = await response.text();

    if (!response.ok) {
        let message = `Error de API (${response.status}).`;

        try {
            const errorData = JSON.parse(responseText);
            message = errorData.message || message;
        } catch {
            if (responseText) message = responseText;
        }

        throw new Error(message);
    }

    if (response.status === 204 || !responseText) return null;

    return JSON.parse(responseText);
}

function toApiProduct(product) {
    return {
        id: product.id,
        name: product.name,
        price: Number(product.price),
        description: product.description,
        image: product.image,
        stock: Number(product.stock),
        categoria: {
            id: product.category,
        },
    };
}

export async function getCategories() {
    return request('/categorias');
}

export async function getProducts() {
    const products = await request('/productos');

    return products.map((product) => ({
        ...product,
        category: product.categoria?.id ?? '',
        price: Number(product.price),
    }));
}

export async function createProduct(product) {
    return request('/productos', {
        method: 'POST',
        body: toApiProduct(product),
    });
}

export async function updateProduct(id, product) {
    return request(`/productos/${encodeURIComponent(id)}`, {
        method: 'PUT',
        body: toApiProduct(product),
    });
}

export async function deleteProduct(id) {
    return request(`/productos/${encodeURIComponent(id)}`, {
        method: 'DELETE',
    });
}

export async function loginApi(email, password) {
    return request('/auth/login', {
        method: 'POST',
        body: { email, password },
    });
}

export async function registerApi(form) {
    return request('/auth/registro', {
        method: 'POST',
        body: {
            nombre: form.nombre,
            email: form.email,
            password: form.password,
        },
    });
}

export async function createOrderApi(order) {
    return request('/pedidos', {
        method: 'POST',
        body: order,
    });
}


    export async function getAdminOrdersApi() {
        return request("/pedidos");
    }

    export async function getMyOrdersApi() {
        return request("/pedidos/mis-pedidos");
    }

    export async function getMyOrderByCodeApi(code) {
        return request(`/pedidos/mis-pedidos/${encodeURIComponent(code)}`);
    }


export async function createCategoryApi(category) {
    return request('/categorias', {
        method: 'POST',
        body: category,
    });
}

export async function updateCategoryApi(id, category) {
    return request(`/categorias/${encodeURIComponent(id)}`, {
        method: 'PUT',
        body: category,
    });
}

export async function deleteCategoryApi(id) {
    return request(`/categorias/${encodeURIComponent(id)}`, {
        method: 'DELETE',
    });
}

export async function getUsersApi() {
    return request('/auth/usuarios');
}

export async function updateUserRoleApi(id, rol) {
    return request(`/auth/usuarios/${encodeURIComponent(id)}/rol`, {
        method: 'PATCH',
        body: { rol },
    });
}
export async function logoutApi() {
    return request("/auth/logout", { method: "POST" });
}
