<script setup lang="ts">
import AuthLayout from "../../layouts/AuthLayout.vue";
import LoginForm from "../../components/forms/LoginForm.vue";
</script>

<template>
  <AuthLayout>
    <div>
      <p class="font-mono text-xs font-semibold uppercase tracking-[0.24em] text-primary">
        Welcome back
      </p>

      <h1 class="mt-3 text-3xl font-bold text-on-surface">
        Login
      </h1>

      <p class="mt-3 text-sm leading-6 text-on-surface-variant">
        Access the candidate or reviewer workspace.
      </p>

      <div class="mt-8">
        <LoginForm />
      </div>
    </div>
  </AuthLayout>
</template>