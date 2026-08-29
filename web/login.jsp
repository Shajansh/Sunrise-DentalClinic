<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>

<%
    String error = (String) request.getAttribute("error");
    String cp = request.getContextPath();
%>

<!DOCTYPE html>

<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width, initial-scale=1.0"
    >

    <title>
        Login | Sunrise Dental Clinic
    </title>

    <link
        href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700&family=Manrope:wght@500;600;700;800&display=swap"
        rel="stylesheet"
    >

    <link
        rel="stylesheet"
        href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
    >

    <style>

        * {
            box-sizing: border-box;
        }

        html,
        body {
            min-height: 100%;
        }

        body {
            margin: 0;
            min-height: 100vh;
            font-family: 'DM Sans','Segoe UI',sans-serif;
            color: #241a16;
            background: #f8eee8;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 30px;
            overflow-x: hidden;
        }

        body:before {
            content: "";
            position: fixed;
            inset: 0;
            background:
                radial-gradient(
                    circle at 78% 18%,
                    rgba(247,156,85,.20),
                    transparent 28rem
                ),
                radial-gradient(
                    circle at 8% 85%,
                    rgba(159,8,1,.08),
                    transparent 25rem
                );
            pointer-events: none;
        }

        .login-shell {
            width: min(1180px,100%);
            min-height: 650px;
            display: grid;
            grid-template-columns: 1.08fr .92fr;
            background: #fff;
            border: 1px solid #eadbd3;
            border-radius: 34px;
            overflow: hidden;
            box-shadow: 0 35px 90px rgba(90,48,28,.16);
            position: relative;
        }

        .brand {
            position: relative;
            padding: 58px 56px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            color: #fff;
            background: linear-gradient(
                135deg,
                #1a1210 0%,
                #311610 50%,
                #9f3211 100%
            );
            overflow: hidden;
        }

        .brand:before {
            content: "";
            position: absolute;
            width: 400px;
            height: 400px;
            border-radius: 50%;
            border: 1px solid rgba(255,255,255,.11);
            right: -235px;
            top: -125px;
        }

        .brand:after {
            content: "";
            position: absolute;
            width: 210px;
            height: 210px;
            border-radius: 50%;
            background: linear-gradient(
                140deg,
                rgba(247,156,85,.26),
                rgba(230,96,32,.04)
            );
            left: -90px;
            bottom: -80px;
        }

        .brand > * {
            position: relative;
            z-index: 1;
        }

        .brand-mark {
            width: 68px;
            height: 68px;
            border-radius: 22px;
            background: linear-gradient(135deg,#f79c55,#e66020);
            display: grid;
            place-items: center;
            font-size: 29px;
            box-shadow: 0 18px 40px rgba(230,96,32,.30);
            margin-bottom: 30px;
        }

        .brand h1 {
            font-family: 'Manrope',sans-serif;
            font-size: 56px;
            line-height: .98;
            margin: 0;
            font-weight: 800;
            letter-spacing: -2.6px;
        }

        .brand h2 {
            font-family: 'Manrope',sans-serif;
            font-size: 21px;
            font-weight: 600;
            margin: 15px 0 0;
            color: #f1ddd3;
        }

        .brand p {
            max-width: 530px;
            color: #d9c7bf;
            font-size: 12.5px;
            line-height: 1.8;
            margin: 24px 0 0;
        }

        .brand-points {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
            margin-top: 28px;
        }

        .brand-point {
            font-size: 9px;
            color: #ead8d0;
            display: flex;
            align-items: center;
            gap: 7px;
            padding: 8px 10px;
            border: 1px solid rgba(255,255,255,.10);
            border-radius: 999px;
            background: rgba(255,255,255,.05);
        }

        .brand-point i {
            color: #f7a46b;
        }

        .login-card {
            padding: 58px 54px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            background: linear-gradient(180deg,#fff 0%,#fffbf8 100%);
        }

        .login-logo {
            width: 58px;
            height: 58px;
            border-radius: 18px;
            background: #fff0e7;
            color: #dc591d;
            border: 1px solid #f0d2c2;
            display: grid;
            place-items: center;
            font-size: 24px;
            margin: 0 0 23px;
        }

        .login-card h3 {
            font-family: 'Manrope',sans-serif;
            font-size: 28px;
            letter-spacing: -.9px;
            margin: 0;
            font-weight: 800;
            color: #211713;
        }

        .subtitle {
            color: #8f7b72;
            font-size: 10.5px;
            margin: 7px 0 28px;
        }

        .field {
            margin-bottom: 16px;
        }

        .field label {
            display: block;
            font-size: 9px;
            font-weight: 800;
            color: #65544d;
            margin: 0 0 7px 2px;
            letter-spacing: .35px;
        }

        .input-wrap {
            position: relative;
        }

        .input-wrap i {
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: #d85a21;
            font-size: 14px;
        }

        .input-wrap input {
            width: 100%;
            height: 49px;
            padding: 0 15px 0 43px;
            border: 1px solid #e4d6cf;
            background: #fff;
            border-radius: 13px;
            outline: none;
            font-size: 11px;
            color: #30241f;
            transition: .2s;
        }

        .input-wrap input::placeholder {
            color: #b5a49b;
        }

        .input-wrap input:focus {
            box-shadow: 0 0 0 4px rgba(230,96,32,.09);
            border-color: #e98b5e;
        }

        .login-btn {
            width: 100%;
            height: 49px;
            border: 0;
            border-radius: 13px;
            background: linear-gradient(135deg,#e66020,#c94613);
            color: #fff;
            font-size: 10.5px;
            font-weight: 800;
            cursor: pointer;
            margin-top: 5px;
            box-shadow: 0 13px 29px rgba(230,96,32,.22);
            transition: .2s;
        }

        .login-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 18px 36px rgba(230,96,32,.28);
        }

        .error {
            background: #fff0ee;
            color: #a23530;
            border: 1px solid #efcfca;
            border-radius: 11px;
            padding: 10px 12px;
            font-size: 9.5px;
            margin-bottom: 15px;
        }

        .secure-note {
            text-align: center;
            color: #9d8c84;
            font-size: 8.5px;
            margin-top: 17px;
        }

        .footer {
            position: fixed;
            bottom: 11px;
            left: 0;
            right: 0;
            text-align: center;
            color: #a29189;
            font-size: 8px;
        }

        @media (max-width:900px) {

            body {
                padding: 18px;
            }

            .login-shell {
                grid-template-columns: 1fr;
                max-width: 600px;
            }

            .brand {
                padding: 38px 34px;
            }

            .brand h1 {
                font-size: 43px;
            }

            .login-card {
                padding: 38px 34px;
            }

            .footer {
                display: none;
            }

        }

        @media (max-width:480px) {

            .brand {
                display: none;
            }

            .login-shell {
                min-height: auto;
                border-radius: 24px;
            }

            .login-card {
                padding: 40px 24px;
            }

            .login-logo {
                margin-left: auto;
                margin-right: auto;
            }

            .login-card h3,
            .subtitle {
                text-align: center;
            }

        }

    </style>

</head>

<body>

    <div class="login-shell">


        <section class="brand">

            <div class="brand-mark">

                <i class="bi bi-heart-pulse-fill"></i>

            </div>


            <h1>
                Sunrise<br>Dental
            </h1>

            <h2>
                Clinic Management System
            </h2>

            <p>
                A secure clinical operations platform for patient registration,
                appointments, treatment records, doctor review, billing and patient services.
            </p>


            <div class="brand-points">

                <div class="brand-point">

                    <i class="bi bi-shield-check"></i>

                    Role-based secure access

                </div>

                <div class="brand-point">

                    <i class="bi bi-database-check"></i>

                    MySQL integrated

                </div>

                <div class="brand-point">

                    <i class="bi bi-heart-pulse"></i>

                    Clinical workflow

                </div>

            </div>

        </section>


        <section class="login-card">

            <div class="login-logo">

                <i class="bi bi-heart-pulse-fill"></i>

            </div>


            <h3>
                Welcome Back
            </h3>

            <div class="subtitle">
                Sign in to the Sunrise Dental secure portal
            </div>


            <%
                if (error != null && !error.trim().isEmpty()) {
            %>

                <div class="error">

                    <i class="bi bi-exclamation-triangle-fill"></i>
                    &nbsp; <%= error %>

                </div>

            <%
                }
            %>


            <form
                action="<%= cp %>/login"
                method="post"
            >


                <div class="field">

                    <label>
                        USERNAME
                    </label>

                    <div class="input-wrap">

                        <i class="bi bi-person-fill"></i>

                        <input
                            type="text"
                            name="username"
                            placeholder="Enter your username"
                            required
                            autocomplete="username"
                        >

                    </div>

                </div>


                <div class="field">

                    <label>
                        PASSWORD
                    </label>

                    <div class="input-wrap">

                        <i class="bi bi-lock-fill"></i>

                        <input
                            type="password"
                            name="password"
                            placeholder="Enter your password"
                            required
                            autocomplete="current-password"
                        >

                    </div>

                </div>


                <button
                    class="login-btn"
                    type="submit"
                >

                    <i class="bi bi-box-arrow-in-right"></i>
                    &nbsp; Sign In Securely

                </button>

            </form>


            <div class="secure-note">

                <i class="bi bi-shield-lock-fill"></i>

                Authorized clinic users only

            </div>

        </section>

    </div>


    <div class="footer">
        © 2026 Sunrise Dental Clinic Management System
    </div>

</body>

</html>