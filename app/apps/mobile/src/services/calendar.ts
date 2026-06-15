import * as Calendar from "expo-calendar";

export interface DeviceEvent {
  id: string;
  title: string;
  startDate: string;
  endDate: string;
  allDay: boolean;
  location?: string;
  calendarTitle?: string;
}

export async function requestCalendarPermissions(): Promise<boolean> {
  const { status } = await Calendar.requestCalendarPermissionsAsync();
  return status === "granted";
}

async function getWritableCalendarId(): Promise<string | null> {
  // iOS exposes a default calendar directly.
  try {
    const def = await Calendar.getDefaultCalendarAsync();
    if (def?.id && def.allowsModifications !== false) return def.id;
  } catch {
    // Android has no default calendar; fall through.
  }

  const calendars = await Calendar.getCalendarsAsync(Calendar.EntityTypes.EVENT);
  const writable = calendars.find((c) => c.allowsModifications);
  return writable?.id ?? calendars[0]?.id ?? null;
}

/**
 * Creates an event in the device calendar. Returns the new event id.
 */
export async function createDeviceEvent(params: {
  title: string;
  startDate: Date;
  endDate: Date;
  notes?: string;
}): Promise<string> {
  const granted = await requestCalendarPermissions();
  if (!granted) {
    throw new Error("Calendar permission not granted");
  }

  const calendarId = await getWritableCalendarId();
  if (!calendarId) {
    throw new Error("No writable calendar found on this device");
  }

  return Calendar.createEventAsync(calendarId, {
    title: params.title,
    startDate: params.startDate,
    endDate: params.endDate,
    notes: params.notes,
    timeZone: undefined,
  });
}

/**
 * Fetches calendar events within an explicit date range across all device calendars.
 */
export async function fetchEventsInRange(start: Date, end: Date): Promise<DeviceEvent[]> {
  const granted = await requestCalendarPermissions();
  if (!granted) {
    throw new Error("Calendar permission not granted");
  }

  const calendars = await Calendar.getCalendarsAsync(Calendar.EntityTypes.EVENT);
  if (!calendars.length) return [];

  const calendarMap = new Map(calendars.map((c) => [c.id, c.title]));
  const events = await Calendar.getEventsAsync(
    calendars.map((c) => c.id),
    start,
    end
  );

  return events
    .map((e) => ({
      id: e.id,
      title: e.title || "(No title)",
      startDate: typeof e.startDate === "string" ? e.startDate : new Date(e.startDate).toISOString(),
      endDate: typeof e.endDate === "string" ? e.endDate : new Date(e.endDate).toISOString(),
      allDay: e.allDay ?? false,
      location: e.location || undefined,
      calendarTitle: calendarMap.get(e.calendarId) || undefined,
    }))
    .sort((a, b) => new Date(a.startDate).getTime() - new Date(b.startDate).getTime());
}

/**
 * Fetches events from now through the next `days` days.
 */
export async function fetchUpcomingEvents(days = 7): Promise<DeviceEvent[]> {
  const start = new Date();
  const end = new Date();
  end.setDate(end.getDate() + days);
  return fetchEventsInRange(start, end);
}
