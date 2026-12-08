<#macro registrationLayout displayInfo=false displayMessage=true displayRequiredFields=false showUsernameInLabel=true>
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml" class="${properties.kcHtmlClass!}">
<head>
    <meta charset="utf-8">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
    <meta name="robots" content="noindex, nofollow">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sigepro - Acceder</title>
    <#if properties.stylesCommon?has_content>
        <#list properties.stylesCommon?split(' ') as style>
            <link href="${url.resourcesCommonPath}/${style}" rel="stylesheet" />
        </#list>
    </#if>
    <#if properties.styles?has_content>
        <#list properties.styles?split(' ') as style>
            <link href="${url.resourcesPath}/${style}" rel="stylesheet" />
        </#list>
    </#if>
    <#if properties.scripts?has_content>
        <#list properties.scripts?split(' ') as script>
            <script src="${url.resourcesPath}/${script}" type="text/javascript"></script>
        </#list>
    </#if>
    <#if scripts??>
        <#list scripts as script>
            <script src="${script}" type="text/javascript"></script>
        </#list>
    </#if>

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        html, body {
            height: 100%;
            width: 100%;
            overflow: hidden;
        }

        body {
            font-family: 'Segoe UI', sans-serif;
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
        }

        /* ── Tarjeta oscura centrada ── */
        .login-card {
            background: rgba(28, 35, 45, 0.92);
            border-radius: 12px;
            padding: 40px 44px;
            width: 100%;
            max-width: 460px;
            box-shadow: 0 20px 56px rgba(0,0,0,0.55);
            animation: fadeUp 0.4s ease;
            color: #ffffff;
            position: relative;
            z-index: 10;
        }

        @keyframes fadeUp {
            from { opacity: 0; transform: translateY(20px); }
            to   { opacity: 1; transform: translateY(0); }
        }

        /* ── Divisor superior ── */
        .card-divider {
            height: 3px;
            background: linear-gradient(90deg, #1a56db, #3a78f2);
            border: none;
            border-radius: 2px;
            margin-bottom: 22px;
        }

        /* ── Título dinámico ── */
        .card-header-title {
            font-size: 1.5rem;
            font-weight: 600;
            color: #e0eaf5;
            margin-bottom: 24px;
            line-height: 1.4;
        }

        .card-header-title h1,
        .card-header-title h2,
        .card-header-title h3 {
            font-size: 1.15rem;
            font-weight: 600;
            color: #e0eaf5;
            margin: 0;
        }

        /* ── Labels ── */
        .login-card label {
            font-size: 1rem;
            color: #c8d8e8;
            margin-bottom: 6px;
            display: block;
            font-weight: 600;
            letter-spacing: 0.4px;
        }

        /* ── Grupos de campo ── */
        .login-card .form-group,
        .login-card .pf-c-form__group {
            margin-bottom: 20px;
        }

        input:invalid {
            box-shadow: none !important;
            outline: none !important;
        }

        input:-moz-submit-invalid {
            box-shadow: none !important;
        }

        .login-card input[type="text"]:focus,
        .login-card input[type="password"]:focus,
        .login-card input[type="email"]:focus {
            border-color: #3a78f2 !important;
            box-shadow: 0 0 0 3px rgba(58, 120, 242, 0.18) !important;
        }

        .login-card input::placeholder {
            color: rgba(255,255,255,0.28);
            font-size: 0.9rem;
        }

        /* ── Autofill azul oscuro ── */
        .login-card input:-webkit-autofill,
        .login-card input:-webkit-autofill:hover,
        .login-card input:-webkit-autofill:focus {
            -webkit-box-shadow: 0 0 0px 1000px #4d627c inset !important;
            -webkit-text-fill-color: #ffffff !important;
            border: 1.5px solid rgba(255,255,255,0.18) !important;
            caret-color: #ffffff;
        }

        /* ── Botón principal ── */
        .login-card input[type="submit"],
        .login-card button[type="submit"] {
            width: 100%;
            padding: 13px;
            background: #1a56db;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 1rem;
            font-weight: 700;
            cursor: pointer;
            letter-spacing: 0.6px;
            transition: background 0.2s, transform 0.1s, box-shadow 0.1s;
            margin-top: 8px;
            -webkit-appearance: none;
            appearance: none;
        }

        .login-card input[type="submit"]:hover,
        .login-card button[type="submit"]:hover {
            background: #1446bb;
            box-shadow: 0 6px 20px rgba(26,86,219,0.5);
            transform: translateY(-1px);
        }

        .login-card input[type="submit"]:active,
        .login-card button[type="submit"]:active {
            transform: translateY(0);
        }

        /* ── Links ── */
        .login-card a {
            color: #5b9bff;
            font-size: 0.85rem;
            text-decoration: none;
            transition: color 0.2s;
        }

        .login-card a:hover {
            color: #88bbff;
            text-decoration: underline;
        }

        /* ── Alertas ── */
        .login-card .alert-error,
        .login-card .alert-warning,
        .login-card .alert-success,
        .login-card .alert-info {
            padding: 11px 16px;
            border-radius: 8px;
            font-size: 0.88rem;
            margin-bottom: 20px;
            line-height: 1.5;
        }

        .login-card .alert-error {
            background: rgba(220, 53, 69, 0.2);
            border-left: 3px solid #dc3545;
            color: #ffb3b8;
        }

        .login-card .alert-warning {
            background: rgba(255, 180, 0, 0.15);
            border-left: 3px solid #ffb400;
            color: #ffe082;
        }

        .login-card .alert-success {
            background: rgba(40, 167, 69, 0.15);
            border-left: 3px solid #28a745;
            color: #a8e6b8;
        }

        .login-card .alert-info {
            background: rgba(58, 120, 242, 0.15);
            border-left: 3px solid #3a78f2;
            color: #a8c8ff;
        }

        /* ── Info section ── */
        .kc-info-wrapper {
            margin-top: 16px;
            text-align: center;
            font-size: 0.85rem;
            color: #a0b0c0;
        }

        .login-card .pf-c-form-control::before,
        .login-card .pf-c-form-control::after {
            display: none !important;
        }

        /* ── Footer ── */
        .page-footer {
            position: fixed;
            bottom: 12px;
            left: 0;
            right: 0;
            display: flex;
            justify-content: space-between;
            padding: 0 24px;
            font-size: 11px;
            color: #aaa;
            z-index: 20;
        }

        .page-footer a {
            color: #5b9bff;
            text-decoration: none;
        }
    </style>
</head>
<body>

    <div class="login-card">

        <div class="card-header-title">
            <#nested "header">
        </div>

        <#if displayMessage && message?has_content>
            <div class="alert-${message.type}">
                ${kcSanitize(message.summary)?no_esc}
            </div>
        </#if>
        
        <hr class="card-divider"/>
        
        <#nested "form">

        <#if displayInfo>
            <div class="kc-info-wrapper">
                <#nested "info">
            </div>
        </#if>

    </div>

    <div class="page-footer">
        <span>© 2025 SIGEPROCP</span>
        <a href="mailto:fing.consejo.posgrado@uce.edu.ec">fing.consejo.posgrado@uce.edu.ec</a>
    </div>

</body>
</html>
</#macro>