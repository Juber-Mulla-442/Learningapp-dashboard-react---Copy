/**
 * Babel configuration for Jest.
 *
 * The production build is handled by Vite, which transpiles JSX with its own
 * esbuild pipeline and never reads this file. To keep that guarantee explicit
 * the config below is scoped to the `test` environment only: when Babel runs
 * with any other environment it returns an empty configuration and leaves the
 * file completely inert.
 */
module.exports = function babelConfig(api) {
    // `api.env('test')` tells Babel this config depends on the environment and
    // makes it read `BABEL_ENV` (falling back to `NODE_ENV`). Jest sets
    // `NODE_ENV=test`, so Jest picks up the config below.
    const isTestEnvironment = api.env('test');

    if (!isTestEnvironment) {
        return {};
    }

    return {
        presets: [
            [
                require.resolve('@babel/preset-react'),
                {
                    // The "automatic" runtime does not require `React` to be in
                    // scope, so test files can use JSX without importing it.
                    runtime: 'automatic',
                },
            ],
        ],
        plugins: [
            // Jest runs the transformed files as CommonJS, so ES module syntax
            // has to be lowered to `require`/`module.exports`.
            require.resolve('@babel/plugin-transform-modules-commonjs'),
            // A dynamic `import()` is what makes `React.lazy` split the route
            // components into separate chunks in the Vite build. Under Jest the
            // runtime is CommonJS and Node refuses to evaluate a dynamic import
            // without `--experimental-vm-modules`, so the expression is lowered
            // here into a promise that resolves a plain `require`. The
            // `require` returns the very object the CommonJS transform built
            // for the module, `{ __esModule: true, default: ... }`, which is
            // the shape `React.lazy` expects.
            function dynamicImportPlugin({ types: t }) {
                return {
                    name: 'transform-dynamic-import',
                    visitor: {
                        CallExpression(path) {
                            const { callee, arguments: args } = path.node;
                            if (!t.isImport(callee)) return;
                            // Only a plain string argument can be turned into a
                            // `require`; anything else is left alone.
                            if (args.length !== 1 || !t.isStringLiteral(args[0])) return;

                            path.replaceWith(
                                t.callExpression(
                                    t.memberExpression(
                                        t.callExpression(
                                            t.memberExpression(
                                                t.identifier('Promise'),
                                                t.identifier('resolve')
                                            ),
                                            []
                                        ),
                                        t.identifier('then')
                                    ),
                                    [
                                        t.arrowFunctionExpression(
                                            [],
                                            t.callExpression(t.identifier('require'), [
                                                t.stringLiteral(args[0].value),
                                            ])
                                        ),
                                    ]
                                )
                            );
                        },
                    },
                };
            },
            // `import.meta.env` is a Vite-only construct. The one place it is
            // used is `src/api/apiClient.js`, where it reads the optional
            // `VITE_API_URL` override. Rewriting `import.meta` to a plain
            // object keeps the module loadable under Jest's CommonJS runtime.
            function importMetaEnvPlugin({ types: t }) {
                return {
                    name: 'transform-import-meta-env',
                    visitor: {
                        MetaProperty(path) {
                            // `import.meta` -> { env: { VITE_API_URL: process.env.VITE_API_URL } }
                            path.replaceWith(
                                t.objectExpression([
                                    t.objectProperty(
                                        t.identifier('env'),
                                        t.objectExpression([
                                            t.objectProperty(
                                                t.identifier('VITE_API_URL'),
                                                t.memberExpression(
                                                    t.memberExpression(
                                                        t.identifier('process'),
                                                        t.identifier('env')
                                                    ),
                                                    t.identifier('VITE_API_URL')
                                                )
                                            ),
                                        ])
                                    ),
                                ])
                            );
                        },
                    },
                };
            },
        ],
    };
};
