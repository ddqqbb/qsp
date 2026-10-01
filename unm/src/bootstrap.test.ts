import { mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { createMemoryHistory } from 'vue-router'
import { describe, expect, it } from 'vitest'
import App from './App.vue'
import { createAppRouter } from './router'

describe('frontend baseline', () => {
  it('registers the bootstrap route', () => {
    const router = createAppRouter(createMemoryHistory())
    expect(router.resolve('/').name).toBe('bootstrap')
  })

  it('mounts the application shell', async () => {
    const router = createAppRouter(createMemoryHistory())
    await router.push('/')
    await router.isReady()

    const wrapper = mount(App, {
      global: { plugins: [createPinia(), router] },
    })

    expect(wrapper.get('h1').text()).toBe('QSP Frontend Build')
    expect(wrapper.text()).toContain('Build identity pending M0-W06')
  })
})
