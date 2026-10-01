import { expect, test } from '@playwright/test'

test('frontend bootstrap loads', async ({ page }) => {
  await page.goto('/')
  await expect(
    page.getByRole('heading', { name: 'QSP Frontend Build' }),
  ).toBeVisible()
  await expect(page.getByText('Build identity pending M0-W06')).toBeVisible()
})
