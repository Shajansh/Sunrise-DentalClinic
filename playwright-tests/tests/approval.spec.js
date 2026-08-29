const { test, expect } = require('@playwright/test');

test('Receptionist can approve and schedule appointment', async ({ page }) => {

    // Receptionist Login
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
        .getByRole('button', { name: /Sign In Securely/i })
        .click();

    // Open Appointment Requests
    await page
        .getByRole('link', { name: /Appointment Requests/i })
        .click();

    // Open first pending request
    await page
        .getByRole('link', { name: /Check Availability/i })
        .first()
        .click();

    // Check Doctor Schedule
    await page
        .getByRole('button', { name: /Check Schedule/i })
        .click();

    // Possible clinic appointment slots
    const timeSlots = [
        '09:00',
        '09:30',
        '10:00',
        '10:30',
        '11:00',
        '11:30',
        '12:00',
        '12:30',
        '14:00',
        '14:30',
        '15:00',
        '15:30',
        '16:00',
        '16:30'
    ];

    // Find first available visible slot
    let slotSelected = false;

    for (const time of timeSlots) {

        const slot = page.getByText(time, { exact: true });

        if (await slot.count() > 0 && await slot.first().isVisible()) {

            try {
                await slot.first().click({
                    timeout: 1000
                });

                slotSelected = true;
                break;

            } catch (error) {
                // Try the next slot
            }
        }
    }

    // Fail test if no available slot exists
    expect(
        slotSelected,
        'No available appointment slot was found'
    ).toBeTruthy();

    // Add Receptionist Note
    await page
        .getByRole('textbox', {
            name: 'Example: Patient informed by'
        })
        .fill(
            'Approved through Playwright automated test'
        );

    // Approve and Schedule
    await page
        .getByRole('button', {
            name: /Approve & Schedule/i
        })
        .click();

    // Verify successful navigation
    await expect(page)
        .toHaveURL(/receptionist|appointment/i);
});