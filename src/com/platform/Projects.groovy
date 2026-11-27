package com.platform

/**
 * Project catalogs — service maps + defaults for each app repo.
 * Jenkinsfile only passes harbor/vault/git overrides; services come from here
 * when config.project is set (or via thin wrappers cinehomePipeline / …).
 */
class Projects implements Serializable {

    static final Map CATALOG = [
        'cinehome': [
            defaults: [
                harborHost         : 'npd-harbor.co',
                harborProject      : 'movie-web',
                gitBranch          : 'main',
                gitRepoUrl         : 'https://github.com/kevinram164/movie-web.git',
                gitopsValuesFile   : 'deploy/dev-k8s/values/values-images.yaml',
                vaultHarborPath    : 'cinehome/harbor',
                vaultGithubPath    : 'platform/github',
                gitCommitEmail     : 'jenkins@cinehome.local',
                tagQuote           : true,
            ],
            services: [
                'movie-api': [
                    dockerfile  : 'Dockerfile',
                    context     : 'apps/movie-api',
                    helmKey     : 'movieApi',
                    watchPath   : 'apps/movie-api',
                    snapshotMode: 'full',
                ],
                'movie-web': [
                    dockerfile  : 'Dockerfile',
                    context     : 'phim-web-interface',
                    helmKey     : 'movieWeb',
                    watchPath   : 'phim-web-interface',
                    snapshotMode: 'time',
                ],
                'media-worker': [
                    dockerfile  : 'Dockerfile',
                    context     : 'apps/media-worker',
                    helmKey     : 'mediaWorker',
                    watchPath   : 'apps/media-worker',
                    snapshotMode: 'full',
                ],
            ],
        ],

        'banking-demo': [
            defaults: [
                harborHost         : 'npd-harbor.co',
                harborProject      : 'banking-demo',
                gitBranch          : 'dev-k8s',
                gitRepoUrl         : 'https://github.com/kevinram164/banking-demo.git',
                gitopsValuesFile   : 'deploy/dev-k8s/values/values-images.yaml',
                vaultHarborPath    : 'platform/harbor',
                vaultGithubPath    : 'platform/github',
                gitCommitEmail     : 'jenkins@banking-demo.local',
                tagQuote           : false,
            ],
            sharedTriggers: [
                [path: 'phase8-application-v3/common/', except: ['frontend', 'frontend-green']],
            ],
            services: [
                'api-producer': [
                    dockerfile  : 'phase8-application-v3/producer/Dockerfile',
                    context     : '.',
                    helmKey     : 'api-producer',
                    snapshotMode: 'full',
                ],
                'auth-service': [
                    dockerfile  : 'phase8-application-v3/services/auth-service/Dockerfile',
                    context     : '.',
                    helmKey     : 'auth-service',
                    snapshotMode: 'full',
                ],
                'account-service': [
                    dockerfile  : 'phase8-application-v3/services/account-service/Dockerfile',
                    context     : '.',
                    helmKey     : 'account-service',
                    snapshotMode: 'full',
                ],
                'transfer-service': [
                    dockerfile  : 'phase8-application-v3/services/transfer-service/Dockerfile',
                    context     : '.',
                    helmKey     : 'transfer-service',
                    snapshotMode: 'full',
                ],
                'notification-service': [
                    dockerfile  : 'phase8-application-v3/services/notification-service/Dockerfile',
                    context     : '.',
                    helmKey     : 'notification-service',
                    snapshotMode: 'full',
                ],
                'shop-bridge': [
                    dockerfile  : 'phase8-application-v3/services/shop-bridge/Dockerfile',
                    context     : '.',
                    helmKey     : 'shop-bridge',
                    snapshotMode: 'full',
                ],
                'frontend': [
                    dockerfile  : 'Dockerfile',
                    context     : 'frontend',
                    helmKey     : 'frontend',
                    watchPath   : 'frontend',
                    snapshotMode: 'time',
                ],
                // Blue-Green FE v2 — folder frontend-green/ (không dùng UI_VARIANT)
                'frontend-green': [
                    dockerfile  : 'Dockerfile',
                    context     : 'frontend-green',
                    helmKey     : 'frontend-green',
                    watchPath   : 'frontend-green',
                    snapshotMode: 'time',
                ],
            ],
        ],

        'aiops': [
            defaults: [
                harborHost         : 'harbor-platform.apps.ocp01.npd.co',
                harborProject      : 'aiops',
                gitBranch          : 'main',
                gitRepoUrl         : 'https://github.com/kevinram164/Open-Source-AIOps-Platform.git',
                gitopsValuesFile   : 'gitops/values-images-incident-api.yaml',
                vaultHarborPath    : 'aiops/harbor',
                vaultGithubPath    : 'platform/github',
                gitCommitEmail     : 'jenkins@aiops.local',
                tagQuote           : true,
            ],
            services: [
                'incident-api': [
                    dockerfile       : 'Dockerfile',
                    context          : 'components/incident-api',
                    helmKey          : 'image',
                    watchPath        : 'components/incident-api',
                    snapshotMode     : 'full',
                    gitopsValuesFile : 'gitops/values-images-incident-api.yaml',
                ],
                'rca-agent': [
                    dockerfile       : 'Dockerfile',
                    context          : 'components/rca-agent',
                    helmKey          : 'image',
                    watchPath        : 'components/rca-agent',
                    snapshotMode     : 'full',
                    gitopsValuesFile : 'gitops/values-images-rca-agent.yaml',
                ],
                'remediation-controller': [
                    dockerfile       : 'Dockerfile',
                    context          : 'components/remediation-controller',
                    helmKey          : 'image',
                    watchPath        : 'components/remediation-controller',
                    snapshotMode     : 'full',
                    gitopsValuesFile : 'gitops/values-images-remediation-controller.yaml',
                ],
                'aiops-console': [
                    dockerfile       : 'Dockerfile',
                    context          : 'components/aiops-console',
                    helmKey          : 'image',
                    watchPath        : 'components/aiops-console',
                    snapshotMode     : 'full',
                    gitopsValuesFile : 'gitops/values-images-aiops-console.yaml',
                ],
            ],
        ],

        'npd-shop': [
            defaults: [
                harborHost         : 'npd-harbor.co',
                harborProject      : 'npd-shop',
                gitBranch          : 'main',
                gitRepoUrl         : 'https://github.com/kevinram164/npd-shop.git',
                gitopsValuesFile   : 'deploy/dev-k8s/values/values-images.yaml',
                vaultHarborPath    : 'npd-shop/harbor',
                vaultGithubPath    : 'platform/github',
                gitCommitEmail     : 'jenkins@npd-shop.local',
                tagQuote           : true,
            ],
            sharedTriggers: [
                [path: 'services/common/', except: ['shop-web']],
                [path: 'services/requirements.txt', except: ['shop-web']],
            ],
            services: [
                'gateway': [
                    dockerfile  : 'gateway/Dockerfile',
                    context     : 'services',
                    helmKey     : 'gateway',
                    watchPath   : 'services/gateway',
                    snapshotMode: 'full',
                ],
                'auth-service': [
                    dockerfile  : 'auth-service/Dockerfile',
                    context     : 'services',
                    helmKey     : 'authService',
                    watchPath   : 'services/auth-service',
                    snapshotMode: 'full',
                ],
                'catalog-service': [
                    dockerfile  : 'catalog-service/Dockerfile',
                    context     : 'services',
                    helmKey     : 'catalogService',
                    watchPath   : 'services/catalog-service',
                    snapshotMode: 'full',
                ],
                'order-service': [
                    dockerfile  : 'order-service/Dockerfile',
                    context     : 'services',
                    helmKey     : 'orderService',
                    watchPath   : 'services/order-service',
                    snapshotMode: 'full',
                ],
                'payment-worker': [
                    dockerfile  : 'payment-worker/Dockerfile',
                    context     : 'services',
                    helmKey     : 'paymentWorker',
                    watchPath   : 'services/payment-worker',
                    snapshotMode: 'full',
                ],
                'shop-web': [
                    dockerfile  : 'Dockerfile',
                    context     : 'frontend',
                    helmKey     : 'shopWeb',
                    watchPath   : 'frontend',
                    snapshotMode: 'time',
                ],
            ],
        ],

        // fineract-server: Gradle + DinD rồi Kaniko đóng JAR (Jenkinsfile riêng).
        // UI: repo npd-fineract-web-ui (không mirror trong repo này nữa).
        'npd-fineract': [
            defaults: [
                harborHost           : 'npd-harbor.co',
                harborProject        : 'npd-fineract',
                gitBranch            : 'dev-k8s',
                gitRepoUrl           : 'https://github.com/kevinram164/npd-fineract.git',
                gitopsValuesFile     : 'deploy/dev-k8s/values/values-images.yaml',
                vaultHarborPath      : 'fineract/harbor',
                vaultGithubPath      : 'platform/github',
                gitCommitEmail       : 'jenkins@npd-fineract.local',
                tagQuote             : true,
            ],
            sharedTriggers: [
                [path: 'fineract-core/'],
                [path: 'fineract-provider/'],
                [path: 'fineract-loan/'],
                [path: 'fineract-savings/'],
                [path: 'fineract-accounting/'],
                [path: 'build.gradle'],
                [path: 'settings.gradle'],
                [path: 'gradle/'],
                [path: 'buildSrc/'],
            ],
            services: [
                'fineract-server': [
                    dockerfile  : 'Dockerfile',
                    context     : 'docker/fineract-server',
                    helmKey     : 'fineract',
                    watchPath   : 'fineract-provider',
                    snapshotMode: 'full',
                ],
            ],
        ],

        // Mifos / Fineract Angular UI — build source, bump tag trong npd-fineract GitOps.
        'npd-fineract-web-ui': [
            defaults: [
                harborHost           : 'npd-harbor.co',
                harborProject        : 'npd-fineract',
                gitBranch            : 'main',
                gitRepoUrl           : 'https://github.com/kevinram164/npd-fineract-web-ui.git',
                gitopsRepoUrl        : 'https://github.com/kevinram164/npd-fineract.git',
                gitopsBranch         : 'dev-k8s',
                gitopsValuesFile     : 'deploy/dev-k8s/values/values-images.yaml',
                vaultHarborPath      : 'fineract/harbor',
                vaultGithubPath      : 'platform/github',
                gitCommitEmail       : 'jenkins@npd-fineract-web-ui.local',
                tagQuote             : true,
                kanikoMemoryRequest  : '4Gi',
                kanikoMemoryLimit    : '8Gi',
                kanikoCpuRequest     : '500m',
                kanikoCpuLimit       : '4',
            ],
            services: [
                'web-app': [
                    dockerfile  : 'Dockerfile',
                    context     : '.',
                    helmKey     : 'webapp',
                    watchPath   : 'src',
                    snapshotMode: 'full',
                ],
            ],
        ],
    ]

    static Map get(String project) {
        def key = (project ?: '').trim()
        if (!CATALOG.containsKey(key)) {
            throw new IllegalArgumentException(
                "Unknown project '${key}'. Known: ${CATALOG.keySet().sort().join(', ')}"
            )
        }
        return CATALOG[key]
    }
}
