import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import CategoriesPage from '../pages/CategoriesPage.jsx';
import { mockApi } from './mockApi.js';

async function renderCategoriesPage() {
    const view = render(
        <MemoryRouter>
            <CategoriesPage />
        </MemoryRouter>
    );
    await screen.findByText('16 producto(s) encontrados');
    return view;
}

describe('CategoriesPage', () => {
    beforeEach(() => {
        localStorage.removeItem('mil-sabores-products');
        localStorage.removeItem('mil-sabores-categories');
        mockApi();
    });

    it('muestra los 16 productos del catálogo', async () => {
        await renderCategoriesPage();

        expect(screen.getByText('16 producto(s) encontrados')).toBeTruthy();
        expect(
            screen.getByRole('heading', { name: 'Torta Cuadrada de Chocolate' })
        ).toBeTruthy();
    });

    it('filtra los productos por categoría', async () => {
        await renderCategoriesPage();

        fireEvent.click(screen.getByRole('button', { name: 'Sin Gluten' }));

        expect(screen.getByText('2 producto(s) encontrados')).toBeTruthy();
        expect(
            screen.getByRole('heading', { name: 'Brownie Sin Gluten' })
        ).toBeTruthy();
        expect(
            screen.queryByRole('heading', { name: 'Torta Cuadrada de Chocolate' })
        ).toBeNull();
    });

    it('busca productos por nombre', async () => {
        await renderCategoriesPage();

        fireEvent.change(
            screen.getByRole('searchbox', { name: 'Buscar productos' }),
            { target: { value: 'brownie' } }
        );

        expect(
            await screen.findByText('1 producto(s) encontrados')
        ).toBeTruthy();
    });

    it('muestra un aviso cuando no hay resultados', async () => {
        await renderCategoriesPage();

        fireEvent.change(
            screen.getByRole('searchbox', { name: 'Buscar productos' }),
            { target: { value: 'producto-inexistente' } }
        );

        expect(
            screen.getByRole('heading', { name: 'No encontramos productos' })
        ).toBeTruthy();

        expect(
            screen.getByText('Prueba con otra búsqueda o categoría.')
        ).toBeTruthy();
    });
});