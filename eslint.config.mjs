import { defineConfig, globalIgnores } from "eslint/config";
import nextVitals from "eslint-config-next/core-web-vitals";
import nextTs from "eslint-config-next/typescript";

const eslintConfig = defineConfig([
  ...nextVitals,
  ...nextTs,
  // Override default ignores of eslint-config-next.
  globalIgnores([
    // Default ignores of eslint-config-next:
    ".next/**",
    "out/**",
    "build/**",
    "next-env.d.ts",
    // Hasil build Capacitor (berkas minified) dan mockup Stitch bukan kode sumber.
    "android/app/src/main/assets/**",
    "android/app/build/**",
    "stitch/**",
    "stitch_arulume_offline_photo_enhancer/**",
  ]),
]);

export default eslintConfig;
