import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../stores/authStore";

const LoginPage = () => import("../pages/auth/LoginPage.vue");
const RegisterPage = () => import("../pages/auth/RegisterPage.vue");

const CandidateDashboard = () => import("../pages/candidate/CandidateDashboard.vue");
const CvUploadPage = () => import("../pages/candidate/CvUploadPage.vue");
const JobsPage = () => import("../pages/candidate/JobsPage.vue");
const ApplicationsPage = () => import("../pages/candidate/ApplicationsPage.vue");
const SubmitApplicationPage = () =>
  import("../pages/candidate/SubmitApplicationPage.vue");

const ReviewerDashboard = () => import("../pages/reviewer/ReviewerDashboard.vue");
const MatchReportPage = () => import("../pages/reviewer/MatchReportPage.vue");

const CreateJobPage = () => import("../pages/jobs/CreateJobPage.vue");

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/",
      redirect: "/login",
    },
    {
      path: "/login",
      name: "login",
      component: LoginPage,
      meta: { public: true },
    },
    {
      path: "/register",
      name: "register",
      component: RegisterPage,
      meta: { public: true },
    },
    {
      path: "/candidate",
      name: "candidate-dashboard",
      component: CandidateDashboard,
      meta: { requiresAuth: true, role: "USER" },
    },
    {
      path: "/candidate/cvs",
      name: "candidate-cvs",
      component: CvUploadPage,
      meta: { requiresAuth: true, role: "USER" },
    },
    {
      path: "/candidate/jobs",
      name: "candidate-jobs",
      component: JobsPage,
      meta: { requiresAuth: true, role: "USER" },
    },
    {
      path: "/candidate/apply",
      name: "candidate-apply",
      component: SubmitApplicationPage,
      meta: { requiresAuth: true, role: "USER" },
    },
    {
      path: "/candidate/applications",
      name: "candidate-applications",
      component: ApplicationsPage,
      meta: { requiresAuth: true, role: "USER" },
    },
    {
      path: "/reviewer",
      name: "reviewer-dashboard",
      component: ReviewerDashboard,
      meta: { requiresAuth: true, role: "REVIEWER" },
    },
    {
      path: "/reviewer/reports/:reportId",
      name: "reviewer-match-report",
      component: MatchReportPage,
      meta: { requiresAuth: true, role: "REVIEWER" },
    },
    {
      path: "/reviewer/jobs/create",
      name: "create-job",
      component: CreateJobPage,
      meta: { requiresAuth: true, role: "REVIEWER" },
    },
    {
      path: "/:pathMatch(.*)*",
      redirect: "/login",
    },
  ],
});

router.beforeEach((to) => {
  const authStore = useAuthStore();

  if (to.meta.public && authStore.isAuthenticated) {
    return authStore.role === "REVIEWER" ? "/reviewer" : "/candidate";
  }

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return "/login";
  }

  if (to.meta.role === "USER" && authStore.role !== "USER") {
    return "/reviewer";
  }

  if (to.meta.role === "REVIEWER" && authStore.role !== "REVIEWER") {
    return "/candidate";
  }

  return true;
});