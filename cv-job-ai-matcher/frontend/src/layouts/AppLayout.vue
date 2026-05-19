<script setup lang="ts">
import Sidebar from "../components/layout/Sidebar.vue";
import TopNav from "../components/layout/TopNav.vue";
</script>

<template>
  <div class="min-h-screen bg-background text-on-surface">
    <div class="flex min-h-screen">
      <Sidebar />

      <div class="flex min-h-screen flex-1 flex-col">
        <TopNav />

        <main class="flex-1 p-6 md:p-8">
          <div class="mx-auto w-full max-w-[1440px]">
            <slot />
          </div>
        </main>
      </div>
    </div>
  </div>
</template>