const { test, expect } = require('@playwright/test');

test('Cashier can open invoice with patient and visit details', async ({ page }) => {

    // Cashier Login
    await page.goto(
        'http://localhost:8081/Sunrise-DentalClinic/login.jsp'
    );

    await page
        .getByRole('textbox', { name: 'Enter your username' })
        .fill('cashier');

    await page
        .getByRole('textbox', { name: 'Enter your password' })
        .fill('cashier123');

    await page
        .getByRole('button', { name: /Sign In Securely/i })
        .click();

    // Open all bills
    await page
    .getByRole('link', { name: 'All bills', exact: true })
    .click();

    // Open an existing bill
    await page
        .getByRole('link', { name: 'View' })
        .nth(1)
        .click();

    // Verify invoice sections
    await expect(
        page.getByText('Billed To')
    ).toBeVisible();

    await expect(
        page.getByText('Visit Reference')
    ).toBeVisible();

    // Verify invoice page opened
    await expect(page)
        .toHaveURL(/bill|invoice|cashier/i);
});