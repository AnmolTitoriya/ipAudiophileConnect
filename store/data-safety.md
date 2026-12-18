# Play Console - Data safety answers (draft, check against the current Play help text before submitting)

| Question | Suggested answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **No**: the developer receives nothing. |
| Notes for the form | If a Spotify or YouTube connection is made, data moves directly between the user's phone and that service at the user's request. Play treats transfers a user starts to a third party differently from developer collection; confirm in the Play Console help that this does not need to be declared as "shared". If in doubt, declare it. |
| Client ID typed by the user | Stored only on the device (private app storage) and used only to sign in to Spotify/Google from the phone. Not sent to the developer. |
| Is data encrypted in transit? | Yes (all Spotify and Google requests use HTTPS) |
| Data deletion | Users can tap Disconnect Spotify or Disconnect YouTube, clear app data, or uninstall; access can also be withdrawn at spotify.com/account/apps and security.google.com/settings/security/permissions. |

This app has no built-in Spotify or Google key: each user adds their own in Settings, so it is not limited by one key's 5-user cap. Keep it free with no ads: Spotify's developer policy does not allow commercial use of apps that control Spotify playback.
