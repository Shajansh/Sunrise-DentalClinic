const { test, expect } = require('@playwright/test');

test('Patient can submit appointment request', async ({ page }) => {

    // ==============================
    // PATIENT LOGIN
    // ==============================

    await page.goto(
        'http://localhost:8081/Sunrise-DentalClinic/login.jsp'
    );

    await page
        .getByRole('textbox', { name: 'Enter your username' })
        .fill('patient6874');

    await page
        .getByRole('textbox', { name: 'Enter your password' })
        .fill('Sun@6874');

    await page
        .getByRole('button', { name: /Sign In Securely/i })
        .click();


    // ==============================
    // OPEN APPOINTMENTS
    // ==============================

    await page
        .getByRole('link', { name: /My Appointments/i })
        .click();

    await page
        .getByRole('link', { name: /Request Appointment/i })
        .click();


    // ==============================
    // APPOINTMENT DETAILS
    // ==============================

    await page
        .getByRole('combobox')
        .selectOption('6');

    await page
        .locator('input[name="requestedDate"]')
        .fill('2026-08-28');

    await page
        .locator('input[name="requestedTime"]')
        .fill('14:00');

    await page
        .getByRole('textbox', {
            name: 'Briefly describe why you need'
        })
        .fill('Playwright automated appointment test');


    // ==============================
    // SUBMIT
    // ==============================

    await page
        .getByRole('button', { name: /Submit Request/i })
        .click();


    // ==============================
    // VERIFY
    // ==============================

    await expect(page).toHaveURL(
        /patient.*appointment/i
    );
});