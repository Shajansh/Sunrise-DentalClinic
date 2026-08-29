const { test, expect } = require('@playwright/test');

test('Receptionist can register a new patient', async ({ page }) => {

    await page.goto(
        'http://localhost:8081/Sunrise-DentalClinic/login.jsp'
    );

    // Receptionist Login
    await page
        .getByRole('textbox', { name: 'Enter your username' })
        .fill('reception');

    await page
        .getByRole('textbox', { name: 'Enter your password' })
        .fill('reception123');

    await page
        .getByRole('button', { name: /sign in securely/i })
        .click();

    // Open Patients
    await page
        .getByRole('link', { name: /Patients/i })
        .click();

    // Add New Patient
    await page
        .getByRole('link', { name: /Add New Patient/i })
        .click();

    // Patient Details
    await page
        .getByRole('textbox', { name: 'Use a valid patient name' })
        .fill('Playwright Test Patient');

    await page
        .locator('input[name="email"]')
        .fill('playwright.patient2@test.com');

    await page
        .getByRole('combobox')
        .selectOption('Male');

    await page
        .locator('textarea[name="address"]')
        .fill('Colombo');

    await page
        .locator('input[name="emergencyContact"]')
        .fill('Test Guardian');

    await page
        .locator('input[name="dateOfBirth"]')
        .fill('2000-01-01');

    await page
        .getByRole('textbox', { name: 'Enter a valid emergency phone' })
        .fill('0712345678');

    // Register
    await page
        .getByRole('button', { name: /Register Patient/i })
        .click();

    // Verify registration returned to Patients page
    await expect(page)
        .toHaveURL(/\/receptionist\/patients/);
});