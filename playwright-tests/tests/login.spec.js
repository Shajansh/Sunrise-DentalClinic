const { test, expect } = require('@playwright/test');

test('Receptionist Login Test', async ({ page }) => {

    await page.goto(
        'http://localhost:8081/Sunrise-DentalClinic/login.jsp'
    );

    await page
        .getByRole('textbox', { name: 'Enter your username' })
        .fill('reception');

    await page
        .getByRole('textbox', { name: 'Enter your password' })
        .fill('reception123');

    await page
        .getByRole('button', { name: /sign in securely/i })
        .click();

    await expect(page)
        .toHaveURL(/receptionist\/dashboard/);
});