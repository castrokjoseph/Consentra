import axios from "axios";

const API_URL = process.env.EXPO_PUBLIC_API_URL || "http://localhost:8080/api";

export const apiClient = axios.create({
  baseURL: API_URL,
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
  },
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      const message = error.response.data?.message || "An error occurred";
      console.error("API Error:", message);
    } else if (error.request) {
      console.error("Network Error: No response received");
    } else {
      console.error("Error:", error.message);
    }
    return Promise.reject(error);
  }
);

export const api = {
  dashboard: {
    get: (token: string) =>
      apiClient.get("/v1/dashboard", {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },

  activities: {
    list: (token: string) =>
      apiClient.get("/v1/activities", {
        headers: { Authorization: `Bearer ${token}` },
      }),

    get: (token: string, id: string) =>
      apiClient.get(`/v1/activities/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    create: (token: string, data: CreateActivityRequest) =>
      apiClient.post("/v1/activities", data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    update: (token: string, id: string, data: UpdateActivityRequest) =>
      apiClient.put(`/v1/activities/${id}`, data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    delete: (token: string, id: string) =>
      apiClient.delete(`/v1/activities/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    log: (token: string, id: string, data: LogActivityRequest) =>
      apiClient.post(`/v1/activities/${id}/log`, data, {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },

  users: {
    me: (token: string) =>
      apiClient.get("/v1/users/me", {
        headers: { Authorization: `Bearer ${token}` },
      }),

    update: (token: string, data: UpdateUserRequest) =>
      apiClient.put("/v1/users/me", data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    updateSettings: (token: string, data: UpdateSettingsRequest) =>
      apiClient.put("/v1/users/me/settings", data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    completeOnboarding: (token: string) =>
      apiClient.post("/v1/users/me/complete-onboarding", {}, {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },

  subActivities: {
    list: (token: string, activityId: string) =>
      apiClient.get(`/v1/activities/${activityId}/sub-activities`, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    create: (token: string, activityId: string, data: CreateSubActivityRequest) =>
      apiClient.post(`/v1/activities/${activityId}/sub-activities`, data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    delete: (token: string, activityId: string, subActivityId: string) =>
      apiClient.delete(`/v1/activities/${activityId}/sub-activities/${subActivityId}`, {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },

  sessions: {
    getActive: (token: string) =>
      apiClient.get("/v1/sessions/active", {
        headers: { Authorization: `Bearer ${token}` },
      }),

    start: (token: string, data: StartSessionRequest) =>
      apiClient.post("/v1/sessions/start", data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    complete: (token: string, sessionId: string, data?: CompleteSessionRequest) =>
      apiClient.post(`/v1/sessions/${sessionId}/complete`, data || {}, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    cancel: (token: string, sessionId: string) =>
      apiClient.post(`/v1/sessions/${sessionId}/cancel`, {}, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    week: (token: string) =>
      apiClient.get("/v1/sessions/week", {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },

  reminders: {
    list: (token: string) =>
      apiClient.get("/v1/reminders", {
        headers: { Authorization: `Bearer ${token}` },
      }),

    create: (token: string, data: CreateReminderRequest) =>
      apiClient.post("/v1/reminders", data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    update: (token: string, id: string, data: Partial<CreateReminderRequest> & { isActive?: boolean }) =>
      apiClient.put(`/v1/reminders/${id}`, data, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    delete: (token: string, id: string) =>
      apiClient.delete(`/v1/reminders/${id}`, {
        headers: { Authorization: `Bearer ${token}` },
      }),

    snooze: (token: string, id: string, minutes = 15) =>
      apiClient.post(`/v1/reminders/${id}/snooze?minutes=${minutes}`, {}, {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },

  analytics: {
    get: (token: string) =>
      apiClient.get("/v1/analytics", {
        headers: { Authorization: `Bearer ${token}` },
      }),
  },
};

// Request types
export interface CreateActivityRequest {
  title: string;
  description?: string;
  icon?: string;
  color?: string;
  category?: string;
  goalType?: string;
  targetDurationMinutes?: number;
  targetFrequency?: number;
  frequencyType?: string;
  isPublic?: boolean;
}

export interface UpdateActivityRequest extends Partial<CreateActivityRequest> {
  isArchived?: boolean;
  displayOrder?: number;
}

export interface LogActivityRequest {
  subActivityId?: string;
  completed?: boolean;
  durationMinutes?: number;
  completionPercentage?: number;
  notes?: string;
  mood?: string;
  energyLevel?: number;
  loggedDate?: string;
}

export interface UpdateUserRequest {
  fullName?: string;
  bio?: string;
  timezone?: string;
}

export interface StartSessionRequest {
  activityId?: string;
  sessionType?: "focus" | "pomodoro" | "deep_work";
  plannedDurationMinutes?: number;
}

export interface CompleteSessionRequest {
  sessionQuality?: number;
  interruptionCount?: number;
  notes?: string;
}

export interface CreateReminderRequest {
  title: string;
  message?: string;
  activityId?: string;
  reminderType?: string;
  scheduledTime?: string;
  scheduledDays?: string[];
  timezone?: string;
}

export interface UpdateSettingsRequest {
  theme?: string;
  notificationEnabled?: boolean;
  reminderSound?: string;
  weeklyReportEnabled?: boolean;
  aiInsightsEnabled?: boolean;
  publicActivityDefault?: boolean;
  hydrationGoalMl?: number;
  dailyFocusGoalMinutes?: number;
}

export interface CreateSubActivityRequest {
  title: string;
  description?: string;
  icon?: string;
  color?: string;
  targetDurationMinutes?: number;
  targetFrequency?: number;
}
