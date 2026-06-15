import { create } from "zustand";

interface Activity {
  id: string;
  title: string;
  description?: string;
  icon: string;
  color: string;
  category?: string;
  goalType: string;
  targetDurationMinutes?: number;
  targetFrequency: number;
  frequencyType: string;
  isArchived: boolean;
  isPublic: boolean;
  streak?: {
    currentStreak: number;
    longestStreak: number;
    streakStatus: string;
  };
}

interface ActivityStore {
  activities: Activity[];
  selectedActivity: Activity | null;
  isLoading: boolean;
  error: string | null;
  
  setActivities: (activities: Activity[]) => void;
  setSelectedActivity: (activity: Activity | null) => void;
  addActivity: (activity: Activity) => void;
  updateActivity: (id: string, updates: Partial<Activity>) => void;
  removeActivity: (id: string) => void;
  setLoading: (loading: boolean) => void;
  setError: (error: string | null) => void;
}

export const useActivityStore = create<ActivityStore>((set) => ({
  activities: [],
  selectedActivity: null,
  isLoading: false,
  error: null,

  setActivities: (activities) => set({ activities }),
  
  setSelectedActivity: (activity) => set({ selectedActivity: activity }),
  
  addActivity: (activity) =>
    set((state) => ({ activities: [...state.activities, activity] })),
  
  updateActivity: (id, updates) =>
    set((state) => ({
      activities: state.activities.map((a) =>
        a.id === id ? { ...a, ...updates } : a
      ),
    })),
  
  removeActivity: (id) =>
    set((state) => ({
      activities: state.activities.filter((a) => a.id !== id),
    })),
  
  setLoading: (loading) => set({ isLoading: loading }),
  
  setError: (error) => set({ error }),
}));
