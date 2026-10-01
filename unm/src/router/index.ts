import { createRouter, createWebHistory, type RouterHistory } from 'vue-router'
import BootstrapView from '../views/BootstrapView.vue'

export function createAppRouter(history: RouterHistory = createWebHistory()) {
  return createRouter({
    history,
    routes: [{ path: '/', name: 'bootstrap', component: BootstrapView }],
  })
}
