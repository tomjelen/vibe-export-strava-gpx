# Testing URLs for Manual Testing

This document contains URLs for manual testing of the app's functionality.

## Route URLs

### Direct Route Links
- Web route URL: https://www.strava.com/routes/3195126612745498634
- Mobile route link: https://strava.app.link/EkqHy7FO6Wb

### Expected Behavior
- Both URLs should resolve to the same route and download the same GPX file
- The mobile link will redirect to the web URL format internally

## Event URLs

### Mobile Event Link
- Mobile event link: https://strava.app.link/ryCzeDGP6Wb

### Expected Behavior
- This URL redirects to: `https://www.strava.com/clubs/785600/group_events/1694792/share`
- App should extract club ID (785600) and event ID (1694792)
- If the event has an associated route, it should download the route's GPX file
- If no route is associated, should show error: "Group event does not have an associated route"

## Testing Notes
- Ensure you're authenticated with Strava before testing
- You must be a member of the club (785600) to access the event
- All URLs support both web and mobile app link formats
