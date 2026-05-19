<script setup lang="ts">
import { ref } from "vue";
import { useRouter, RouterLink } from "vue-router";
import { useAuthStore } from "../../stores/authStore";
import { getApiErrorMessage } from "../../api/http";
import type { UserRole } from "../../types/api";

const router = useRouter();
const authStore = useAuthStore();

const username = ref("");
const password = ref("");
const role = ref<UserRole>("USER");
const loading = ref(false);
const error = ref("");

async function submit() {
  error.value = "";

  if (!username.value.trim() || !password.value.trim()) {
    error.value = "Username and password are required.";
    return;
  }

  try {
    loading.value = true;

    const response = await authStore.register({
      username: username.value.trim(),
      password: password.value,
      role: role.value,
    });

    router.push(response.role === "REVIEWER" ? "/reviewer" : "/candidate");
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <form class="space-y-6" @submit.prevent="submit">
    <div>
      <label class="mb-3 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Account role
      </label>

      <div class="grid grid-cols-2 gap-3">
        <button
          class="rounded-xl border p-4 text-left transition"
          :class="
            role === 'USER'
              ? 'border-primary bg-primary/5 text-primary shadow-sm'
              : 'border-outline-variant bg-white text-on-surface-variant hover:border-primary'
          "
          type="button"
          @click="role = 'USER'"
        >
          <p class="font-bold">Candidate</p>
          <p class="mt-1 text-xs">Upload CVs and apply.</p>
        </button>

        <button
          class="rounded-xl border p-4 text-left transition"
          :class="
            role === 'REVIEWER'
              ? 'border-primary bg-primary/5 text-primary shadow-sm'
              : 'border-outline-variant bg-white text-on-surface-variant hover:border-primary'
          "
          type="button"
          @click="role = 'REVIEWER'"
        >
          <p class="font-bold">Reviewer</p>
          <p class="mt-1 text-xs">Review AI reports.</p>
        </button>
      </div>
    </div>

    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Username
      </label>
      <input
        v-model="username"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 text-on-surface outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="candidate1"
        type="text"
      />
    </div>

    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Password
      </label>
      <input
        v-model="password"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 text-on-surface outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="pass123"
        type="password"
      />
    </div>

    <div class="rounded-xl border border-outline-variant bg-surface-low p-4">
      <p class="text-sm leading-6 text-on-surface-variant">
        AI assists with structured CV/job comparison. A human reviewer makes the final decision.
      </p>
    </div>

    <p v-if="error" class="rounded-lg border border-error/20 bg-error-container px-4 py-3 text-sm text-error">
      {{ error }}
    </p>

    <button
      class="w-full rounded-lg bg-primary px-5 py-3 font-bold text-white shadow-sm transition hover:bg-primary-container disabled:cursor-not-allowed disabled:opacity-60"
      :disabled="loading"
      type="submit"
    >
      {{ loading ? "Creating account..." : "Create account" }}
    </button>

    <p class="text-center text-sm text-on-surface-variant">
      Already registered?
      <RouterLink class="font-semibold text-primary hover:underline" to="/login">
        Login
      </RouterLink>
    </p>
  </form>
</template>