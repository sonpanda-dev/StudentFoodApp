import { AwsClient } from "aws4fetch";

/**
 * Worker cấp presigned PUT URL cho Cloudflare R2.
 *
 * App Android gọi:
 *   POST /presign
 *   Authorization: Bearer <APP_TOKEN>
 *   { "path": "community/posts/uid/post_id/0.mp4", "contentType": "video/mp4" }
 *
 * Response:
 *   { "uploadUrl": "https://<account>.r2.cloudflarestorage.com/...?X-Amz-Signature=...",
 *     "publicUrl": "https://pub-xxx.r2.dev/community/posts/uid/post_id/0.mp4" }
 *
 * Sau đó app PUT file trực tiếp lên uploadUrl với header Content-Type giống hệt.
 */
export default {
    async fetch(request, env) {
        const url = new URL(request.url);

        if (request.method === 'OPTIONS') {
            return new Response(null, { headers: corsHeaders() });
        }

        if (url.pathname !== '/presign' || request.method !== 'POST') {
            return json({ error: 'Not found' }, 404);
        }

        if (request.headers.get('Authorization') !== `Bearer ${env.APP_TOKEN}`) {
            return json({ error: 'Unauthorized' }, 401);
        }

        let body;
        try {
            body = await request.json();
        } catch (e) {
            return json({ error: 'Invalid JSON body' }, 400);
        }

        const path = body.path;
        const contentType = body.contentType || 'application/octet-stream';

        if (!path || typeof path !== 'string' || path.includes('..') || path.startsWith('/')) {
            return json({ error: 'Invalid path' }, 400);
        }

        try {
            const client = new AwsClient({
                accessKeyId: env.R2_ACCESS_KEY_ID,
                secretAccessKey: env.R2_SECRET_ACCESS_KEY,
                service: 's3',
                region: 'auto',
            });

            const endpoint = `https://${env.R2_ACCOUNT_ID}.r2.cloudflarestorage.com/${env.R2_BUCKET}/${path}`;

            const signed = await client.sign(endpoint, {
                method: 'PUT',
                headers: { 'Content-Type': contentType },
                aws: { signQuery: true },
            });

            const publicUrl = `${env.PUBLIC_BASE_URL.replace(/\/$/, '')}/${path}`;

            return json({ uploadUrl: signed.url, publicUrl }, 200);
        } catch (e) {
            return json({ error: 'Presign failed: ' + e.message }, 500);
        }
    },
};

function corsHeaders() {
    return {
        'Access-Control-Allow-Origin': '*',
        'Access-Control-Allow-Methods': 'POST, OPTIONS',
        'Access-Control-Allow-Headers': 'Authorization, Content-Type',
    };
}

function json(data, status) {
    return new Response(JSON.stringify(data), {
        status,
        headers: { 'Content-Type': 'application/json' },
    });
}
