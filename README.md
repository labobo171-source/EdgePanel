# EdgePanel

Android app for managing independent BPB Worker Panel and EdgeTunnel deployments.

## Build
GitHub Actions runs `gradle assembleDebug` on every push to `main` and uploads the debug APK as `EdgePanel-debug`.

## Security
- Cloudflare API tokens are entered on-device.
- The app encrypts the saved token with Android Keystore (AES-GCM).
- Never commit API tokens, account secrets, or Worker credentials.

## Current implementation
- Cloudflare token verification.
- Cloudflare account discovery.
- Worker HTTPS health check.
- Links to the upstream BPB Wizard and EdgeTunnel projects.

## Deployment status
The initial app does not claim that either panel has been installed. Automated deployment is being added only against verified, supported upstream installer flows and Cloudflare API permissions.
