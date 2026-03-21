import tsParser from '@typescript-eslint/parser';
import tsPlugin from '@typescript-eslint/eslint-plugin';

export default [
  {
    files: ['src/**/*.ts'],
    languageOptions: {
      parser: tsParser,
    },
    plugins: {
      '@typescript-eslint': tsPlugin,
    },
    rules: {
      indent: ['error', 2],
      'keyword-spacing': ['error', { before: true, after: true }],
      'brace-style': ['error', '1tbs', { allowSingleLine: true }],
      'space-infix-ops': 'error',
      'max-len': [
        'error',
        {
          code: 80,
          ignoreUrls: true,
          ignorePattern: String.raw`^(import\s.+\sfrom\s.+;|\s*\}\sfrom\s.+;)$`,
        },
      ],
    },
  },
];
