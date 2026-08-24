package com.tutorapp.service;

import com.tutorapp.model.BookingSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ZoomService {

    @Value("${zoom.api.key:}")
    private String zoomApiKey;

    @Value("${zoom.api.secret:}")
    private String zoomApiSecret;

    // Placeholder implementation: when credentials are missing, return a dummy link
    // and log an instruction to configure real Zoom credentials.
    public String createMeetingForBooking(BookingSession booking) {
        if (zoomApiKey == null || zoomApiKey.isEmpty() || zoomApiSecret == null || zoomApiSecret.isEmpty()) {
            // Return a clearly-marked placeholder link — this must be replaced when credentials are provided.
            return "https://zoom.placeholder.local/meeting/REPLACE_WITH_ZOOM_CREDENTIALS/booking/" + booking.getId();
        }

        // TODO: Implement real Zoom API call here using OAuth/JWT to create a meeting and return the join URL.
        // This placeholder should be replaced with real integration when credentials are available.
        return "https://zoom.placeholder.local/meeting/CREATED/booking/" + booking.getId();
    }
}
