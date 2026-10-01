import { expect, test } from '@playwright/test'

test('frontend bootstrap loads', async ({ page }) => {
  await page.goto('/')
  await expect(
    page.getByRole('heading', { name: 'QSP Frontend Build' }),
  ).toBeVisible()
  await expect(
    page.getByText('Frontend build baseline is available.'),
  ).toBeVisible()
  await expect(
    page.getByText(/^\s*Frontend build:\s*[0-9a-f]{64}\s*$/),
  ).toBeVisible()
  await expect(
    page.getByText(/^\s*Source revision:\s*(?:[0-9a-f]{40}|UNKNOWN)\s*$/),
  ).toBeVisible()
  await expect(
    page.getByText(/^\s*Build identity hash:\s*[0-9a-f]{64}\s*$/),
  ).toBeVisible()
})
