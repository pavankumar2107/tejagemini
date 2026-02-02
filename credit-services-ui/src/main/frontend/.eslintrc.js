module.exports = {
	root: true,
	parser: "@typescript-eslint/parser",
	plugins: ["@typescript-eslint", "react", "react-hooks"],
	extends: ["eslint:recommended", "plugin:react/recommended"],

	overrides: [
		{
			files: ["**/*.ts", "**/*.tsx"],
			env: { browser: true, es6: true, node: true },
			extends: [
				"eslint:recommended",
				"plugin:@typescript-eslint/eslint-recommended",
				"plugin:@typescript-eslint/recommended",
			],
			globals: {
				Atomics: "readonly",
				SharedArrayBuffer: "readonly",
			},
			parser: "@typescript-eslint/parser",
			parserOptions: {
				ecmaFeatures: { jsx: true },
				ecmaVersion: 2018,
				sourceType: "module",
				project: "./tsconfig.json",
			},
			plugins: ["@typescript-eslint"],
			rules: {
				quotes: ["warn", "double"],
				semi: ["error", "always"],
				"@typescript-eslint/camelcase": "off",
				"@typescript-eslint/no-unused-vars": "off",
			},
		},
	],

	globals: {
		Atomics: "readonly",
		SharedArrayBuffer: "readonly",
	},
	parserOptions: {
		ecmaFeatures: {
			jsx: true,
		},
		ecmaVersion: 2018,
		sourceType: "module",
	},
	env: {
		browser: true,
		commonjs: true,
		node: true,
		es6: true,
		es2017: true,
		es2020: true,
	},
	rules: {
		quotes: ["error", "double"],
		semi: ["error", "always"],
		"@typescript-eslint/no-unused-vars": "off",
		"@typescript-eslint/camelcase": "off",
		"react-hooks/rules-of-hooks": "error",
		"react-hooks/exhaustive-deps": "warn",
		"react/prop-types": "off",
		"react/display-name": "off",
	},
	settings: {
		react: {
			createClass: "createReactClass",
			pragma: "React",
			version: "detect",
		},
		"import/resolver": {
			webpack: {
				config: "webpack.config.js",
			},
		},
	},
};
