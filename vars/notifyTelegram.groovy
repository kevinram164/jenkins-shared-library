#!groovy
/**
 * Gửi thông báo CI/CD Telegram (cùng bot/chat Alertmanager).
 *
 * Vault: secret/platform/alertmanager-telegram
 *   - bot_token (bắt buộc)
 *   - chat_id   (tuỳ chọn; mặc định lab group -1004489182185)
 *
 * Tắt: platformPipeline([ notifyTelegram: false, … ])
 */
def call(Map cfg, String phase, Map extra = [:]) {
    send(this, cfg, phase, extra)
}

def send(def steps, Map cfg, String phase, Map extra = [:]) {
    if (cfg?.notifyTelegram == false) {
        return
    }
    def esc = { String s ->
        if (s == null) {
            return ''
        }
        return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    }
    try {
        def path = (cfg.vaultTelegramPath ?: 'platform/alertmanager-telegram').toString()
        def data = com.platform.VaultClient.readKv2(steps, cfg, path)
        def token = (data.bot_token ?: data.token)?.toString()?.trim()
        if (!token) {
            steps.echo "Telegram notify: missing bot_token in Vault ${path}"
            return
        }
        def chatIdRaw = (data.chat_id ?: cfg.telegramChatId ?: '-1004489182185').toString().trim()
        def chatIdVal = (chatIdRaw ==~ /^-?\d+$/) ? (chatIdRaw as Long) : chatIdRaw

        def project = (cfg.project ?: extra.project ?: 'unknown').toString()
        def job = (steps.env.JOB_NAME ?: project).toString()
        def buildNo = (steps.env.BUILD_NUMBER ?: '?').toString()
        def branch = (cfg.gitBranch ?: steps.env.GIT_BRANCH ?: steps.env.BRANCH_NAME ?: '').toString()
        def commit = (steps.env.GIT_COMMIT ?: '').toString()
        def shortSha = commit ? commit.take(8) : ''
        def target = (steps.params?.BUILD_TARGET ?: extra.buildTarget ?: '').toString()
        def services = (extra.services instanceof List) ? (extra.services as List).join(', ') : (extra.services ?: '')
        def jenkinsBase = (cfg.jenkinsUrl ?: 'https://npd-jenkins.co').toString().replaceAll(/\/$/, '')
        def buildUrl = (steps.env.BUILD_URL ?: "${jenkinsBase}/job/${job}/${buildNo}/").toString()
        def err = (extra.error ?: '').toString()

        def icon = 'ℹ️'
        def title = phase?.toUpperCase() ?: 'INFO'
        if (phase == 'started') {
            icon = '🚀'; title = 'STARTED'
        } else if (phase == 'success') {
            icon = '✅'; title = 'SUCCESS'
        } else if (phase == 'failure') {
            icon = '❌'; title = 'FAILURE'
        } else if (phase == 'aborted') {
            icon = '⏹️'; title = 'ABORTED'
        }

        def lines = []
        lines << "${icon} <b>Jenkins ${title}</b>"
        lines << "project: <code>${esc(project)}</code>"
        lines << "job: <code>${esc(job)}</code> #${esc(buildNo)}"
        if (branch) {
            lines << "branch: <code>${esc(branch)}</code>"
        }
        if (shortSha) {
            lines << "commit: <code>${esc(shortSha)}</code>"
        }
        if (target) {
            lines << "BUILD_TARGET: <code>${esc(target)}</code>"
        }
        if (services) {
            lines << "services: <code>${esc(services.toString())}</code>"
        }
        if (err) {
            lines << "error: <code>${esc(err.take(400))}</code>"
        }
        lines << "<a href=\"${esc(buildUrl)}\">Open build</a>"

        def bodyFile = "${steps.pwd(tmp: true)}/telegram-${phase}-${buildNo}.json"
        steps.writeJSON(
            file: bodyFile,
            json: [
                chat_id                 : chatIdVal,
                text                    : lines.join('\n'),
                parse_mode              : 'HTML',
                disable_web_page_preview: true,
            ],
        )

        steps.withEnv(["TG_BOT_TOKEN=${token}", "TG_BODY_FILE=${bodyFile}"]) {
            def rc = steps.sh(
                script: '''#!/bin/bash
set -euo pipefail
CODE=$(curl -sS -o /tmp/tg-out.json -w '%{http_code}' \
  -X POST "https://api.telegram.org/bot${TG_BOT_TOKEN}/sendMessage" \
  -H 'Content-Type: application/json' \
  --data-binary @"${TG_BODY_FILE}")
if [ "$CODE" != "200" ]; then
  echo "Telegram HTTP $CODE: $(cat /tmp/tg-out.json)" >&2
  exit 22
fi
''',
                returnStatus: true,
            )
            if (rc != 0) {
                steps.echo "Telegram notify failed (phase=${phase}, rc=${rc})"
            }
        }
    } catch (Exception e) {
        steps.echo "Telegram notify skipped (${phase}): ${e.message}"
    }
}
