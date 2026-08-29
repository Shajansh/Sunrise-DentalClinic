const { test, expect } = require('@playwright/test');

test('Medical Assistant can open treatment record', async ({ page }) => {

    // Login
    await page.goto(
        'http://localhost:8081/Sunrise-DentalClinic/login.jsp'
    );

    await page
        .getByRole('textbox', { name: 'Enter your username' })
        .fill('assistant');

    await page
        .getByRole('textbox', { name: 'Enter your password' })
        .fill('assistant123');

    await page
        .getByRole('button', { name: /Sign In Securely/i })
        .click();

    // Open Appointments
    await page
        .getByRole('link', { name: /Appointments/i })
        .click();

    // Open second appointment requiring treatment
    await page
        .getByRole('link', { name: /Open Treatment/i })
        .nth(1)
        .click();

    // Verify treatment/medical record page opened
    await expect(page)
        .toHaveURL(/medical|record|treatment|assistant/i);
});