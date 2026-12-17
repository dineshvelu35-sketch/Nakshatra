# Privacy Policy — Raasi Palan

**Effective date:** 17 December 2026
**App:** Raasi Palan (ராசி பலன்)
**Package name:** `com.raasipalan.app`

## Overview

Raasi Palan is a fully offline horoscope/jaathagam app. It does not collect,
store on a server, transmit, or share any personal data, because it has no
server and no network connection at all — the app does not request the
Android `INTERNET` permission, so it is technically unable to send anything
off your device.

## Information we do not collect

We do not collect, and have no way to receive, any of the following:

- Your name, email address, phone number, or any account/sign-in information
  (the app has no accounts or sign-in of any kind).
- Your birth date, time of birth, or birthplace.
- The horoscope/jaathagam results the app calculates for you.
- Your device's advertising ID, device identifiers, or location.
- Analytics, crash reports, or usage statistics of any kind.

## How your data is stored

The birth details you enter (date, time, place), your chosen theme (Light /
Dark / System), and your chosen language are saved only in the app's private
storage area on your own device (Android `SharedPreferences`), so that they
are still there the next time you open the app. This data:

- Never leaves your device through the app itself — there is no code path
  that sends it anywhere, because the app has no network permission.
- Is deleted automatically if you uninstall the app, or if you clear the
  app's storage/data from Android Settings.
- May be included in Android's own device backup (if you have Android's
  "Back up my data" / Google One backup turned on for your phone). That
  backup is encrypted and controlled entirely by Google/Android on your
  behalf under your own Google account — Raasi Palan's developers have no
  access to it and no visibility into it.

## Sharing feature ("Share as text" / "Share as image")

When you tap Share, Android's own share sheet opens so **you** can choose
which app (WhatsApp, Messages, email, etc.) to send your horoscope reading
to. This is the same system share sheet every Android app uses:

- The content is handed directly from your device to the app you pick —
  it does not pass through Raasi Palan's developers or any server we operate
  (we don't operate one).
- The temporary image file created for "Share as image" is stored only in
  the app's private cache folder and is not accessible to other apps except
  through this one-time, user-initiated share action.

## Links to other apps

Two options in Settings hand a web link to another app on your phone:
"Refer a friend" opens the same Android share sheet described above with a
short message and a download link, and "Explore more apps" opens our
developer page in the Google Play Store app (or your browser if Play isn't
installed). Raasi Palan itself still makes no network connection; once the
Play Store, your browser or the app you share with opens, that app's own
privacy policy applies to what happens there.

## Permissions

Raasi Palan requests no Android permissions related to your personal data
(no location, no contacts, no storage, no camera, no microphone). The only
non-default manifest entry is a `FileProvider`, which exists solely to hand
a locally-generated image to the share sheet above, and it is not exported
or accessible to other apps directly.

## Advertising

This version of Raasi Palan does not include any advertising SDK (e.g.
Google AdMob) and collects no advertising identifier. If a future update
adds ads, this policy and the app's Play Store "Data safety" section will be
updated first, before that update is released, to disclose exactly what an
ad SDK would collect (typically the advertising ID, for ad personalisation
and measurement).

## Children's privacy

Raasi Palan is not directed at children and is not designed to collect any
information from anyone, including children, because it collects nothing at
all. We do not knowingly collect personal information from children under
13 (or the relevant age in your country).

## Changes to this policy

If this policy changes — for example, if a future version adds an
advertising SDK or any network feature — we will update the effective date
above and describe what changed. Continued use of the app after an update
means you accept the revised policy.

## Contact

Questions about this policy or about Raasi Palan can be sent to
**sabbu.ask@gmail.com** (Super Apps for India). Website:
**https://superapps.altivo.in**

---

## Quick reference for the Play Console "Data safety" form

| Data type | Collected | Shared | Purpose |
|---|---|---|---|
| Location (precise or approximate) | No | – | – |
| Personal info (name, email, etc.) | No | – | – |
| Financial info | No | – | – |
| Health / fitness | No | – | – |
| Messages | No | – | – |
| Photos / videos / audio | No | – | – |
| Files and docs | No | – | – |
| App activity (app interactions, in-app search, installed apps) | No | – | – |
| Web browsing history | No | – | – |
| App info and performance (crash logs, diagnostics) | No | – | – |
| Device or other IDs (advertising ID) | No | – | – |

Data is **not** encrypted in transit (there is no transit — nothing is
sent). There is nothing to delete on a server, so no "request data
deletion" flow is needed; uninstalling the app removes everything.

*(If ads are integrated later, update the "Device or other IDs" row to
Collected = Yes / Shared = Yes (ad network) / Purpose = Advertising,
analytics, and add the ad SDK's own privacy policy link here.)*
