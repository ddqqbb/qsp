<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElButton } from 'element-plus'
import 'element-plus/es/components/button/style/css'

const buildIdentity = ref({
  frontendBuildId: 'UNKNOWN',
  sourceRevision: 'UNKNOWN',
  buildIdentityHash: 'UNKNOWN',
})
const hasBuildIdentity = ref(false)
onMounted(async () => {
  try {
    const response = await globalThis.fetch(
      `${import.meta.env.BASE_URL}qsp-build-info.json`,
    )
    if (response.ok) {
      const info = await response.json()
      buildIdentity.value = {
        frontendBuildId: info.frontendBuildId,
        sourceRevision: info.sourceRevision,
        buildIdentityHash: info.buildIdentityHash,
      }
      hasBuildIdentity.value = true
    }
  } catch {
    // Development server has no generated build metadata.
  }
})
</script>

<template>
  <main class="bootstrap">
    <h1>QSP Frontend Build</h1>
    <p>Frontend build baseline is available.</p>
    <p v-if="hasBuildIdentity">
      Frontend build: {{ buildIdentity.frontendBuildId }}
    </p>
    <p v-if="hasBuildIdentity">
      Source revision: {{ buildIdentity.sourceRevision }}
    </p>
    <p v-if="hasBuildIdentity">
      Build identity hash: {{ buildIdentity.buildIdentityHash }}
    </p>
    <p v-else>Build identity: UNKNOWN</p>
    <ElButton type="primary" disabled> Operator console pending </ElButton>
  </main>
</template>
