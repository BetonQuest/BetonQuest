import { init } from "https://esm.sh/@faststats/web@0.17";
import { errorTracking } from "https://esm.sh/@faststats/web@0.17/error";
import { sessionReplay } from "https://esm.sh/@faststats/web@0.17/replay";
import { webVitals } from "https://esm.sh/@faststats/web@0.17/web-vitals";

function getConsentOptions() {
  const consent = globalThis.__md_get("__consent");
  if (!consent) return { consent: "pending", cookieless: "untilGranted" };

  return { consent: consent.analytics ? "granted" : "denied", cookieless: "never" };
}

init({
  siteKey: "50d515577b9fff402b3b07c8c777f751",
  ...getConsentOptions(),
  extensions: [
    errorTracking(),
    webVitals(),
    sessionReplay(),
  ],
});
