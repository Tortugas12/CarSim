// Use from eslint.config.mjs: import limits from "./config/eslint-limits.mjs"; export default [limits];
export default {
  rules: {
    "max-lines": ["error", 300],
    "max-lines-per-function": ["error", 60],
    complexity: ["error", 10],
    "max-depth": ["error", 4],
    "max-params": ["error", 6],
    "max-len": ["error", 120],
  },
};
