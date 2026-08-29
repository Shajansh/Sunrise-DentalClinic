const { test, expect } = require('@playwright/test');

test('Doctor can open medical record for review', async ({ page }) => {

    // Doctor Login
    await page.goto(
        'http://localhost:8081/Sunrise-DentalClinic/login.jsp'
    );

    await page
        .getByRole('textbox', { name: 'Enter your username' })
        .fill('doctor2');

    await page
        .getByRole('textbox', { name: 'Enter your password' })
        .fill('doctor2123');

    await page
        .getByRole('button', { name: /Sign In Securely/i })
        .click();

    // Open Medical Records
    await page
        .getByRole('link', { name: /Medical Records/i })
        .click();

    // Open first record waiting for review
    await page
        .getByRole('link', { name: /Review Record/i })
        .first()
        .click();

    // Verify medical record review page opened
    await expect(page)
        .toHaveURL(/doctor.*medical|medical.*record/i);
});