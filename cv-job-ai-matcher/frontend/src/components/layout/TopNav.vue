<script setup lang="ts">
import { computed } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../../stores/authStore";

const router = useRouter();
const authStore = useAuthStore();

const roleLabel = computed(() => {
  return authStore.role === "REVIEWER" ? "Reviewer" : "Candidate";
});

function logout() {
  authStore.logout();
  router.push("/login");
}
</script>

<template>
  <header
    class="sticky top-0 z-40 flex h-16 items-center justify-between border-b border-outline-variant bg-surface/95 px-6 backdrop-blur"
  >
    <div>
      <p class="font-mono text-[10px] font-semibold uppercase tracking-[0.24em] text-primary">
        {{ roleLabel }} Workspace
      </p>
      <p class="text-sm text-on-surface-variant">
        AI-assisted applicant tracking platform
      </p>
    </div>

    <div class="flex items-center gap-4">
      <div class="hidden text-right sm:block">
        <p class="text-sm font-semibold text-on-surface">
          {{ authStore.username }}
        </p>
        <p class="font-mono text-[10px] font-semibold uppercase tracking-wider text-secondary">
          {{ authStore.role }}
        </p>
      </div>

      <div
        class="flex h-9 w-9 items-center justify-center rounded-full border border-outline-variant bg-white font-mono text-xs font-bold text-primary"
      >
        {{ authStore.username?.slice(0, 2).toUpperCase() ?? "U" }}
      </div>

      <button
        class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm font-semibold text-on-surface-variant transition hover:border-primary hover:text-primary"
        type="button"
        @click="logout"
      >
        Logout
      </button>
    </div>
  </header>
</template>