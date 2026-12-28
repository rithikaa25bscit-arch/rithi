(() => {
  const form = document.getElementById("auth-form");
  const formTitle = document.getElementById("form-title");
  const formSubtitle = document.getElementById("form-subtitle");
  const statusBanner = document.getElementById("status-banner");

  const nameField = document.getElementById("name-field");
  const nameInput = document.getElementById("full-name");
  const nameError = document.getElementById("name-error");

  const emailInput = document.getElementById("email");
  const emailError = document.getElementById("email-error");

  const passwordField = document.getElementById("password-field");
  const passwordInput = document.getElementById("password");
  const passwordError = document.getElementById("password-error");
  const togglePasswordBtn = document.getElementById("toggle-password");
  const eyeIcon = document.getElementById("eye-icon");
  const eyeOffIcon = document.getElementById("eye-off-icon");

  const rememberRow = document.getElementById("remember-row");
  const forgotBtn = document.getElementById("forgot-btn");
  const submitBtn = document.getElementById("submit-btn");

  const socialDivider = document.getElementById("social-divider");
  const socialGrid = document.getElementById("social-grid");
  const switchText = document.getElementById("switch-text");
  const switchModeBtn = document.getElementById("switch-mode-btn");

  /** @type {"login" | "signup" | "reset"} */
  let mode = "login";

  function clearErrors() {
    [nameInput, emailInput, passwordInput].forEach((input) => {
      input.removeAttribute("aria-invalid");
    });
    nameError.textContent = "";
    emailError.textContent = "";
    passwordError.textContent = "";
  }

  function showStatus(type, message) {
    statusBanner.className = `status-banner ${type}`;
    statusBanner.textContent = message;
    statusBanner.hidden = false;
  }

  function hideStatus() {
    statusBanner.hidden = true;
    statusBanner.textContent = "";
  }

  function setMode(nextMode) {
    mode = nextMode;
    clearErrors();
    hideStatus();

    const isLogin = mode === "login";
    const isSignup = mode === "signup";
    const isReset = mode === "reset";

    nameField.hidden = !isSignup;
    passwordField.hidden = isReset;
    rememberRow.hidden = !isLogin;
    forgotBtn.hidden = !isLogin;
    socialDivider.hidden = isReset;
    socialGrid.hidden = isReset;

    nameInput.required = isSignup;
    passwordInput.required = !isReset;
    passwordInput.autocomplete = isSignup ? "new-password" : "current-password";

    if (isLogin) {
      formTitle.textContent = "Welcome back";
      formSubtitle.textContent = "Enter your details to sign in to your account.";
      submitBtn.textContent = "Sign in";
      switchText.textContent = "Don't have an account?";
      switchModeBtn.textContent = "Create one";
    } else if (isSignup) {
      formTitle.textContent = "Create your account";
      formSubtitle.textContent = "Start using Flash in less than a minute.";
      submitBtn.textContent = "Create account";
      switchText.textContent = "Already have an account?";
      switchModeBtn.textContent = "Sign in";
    } else {
      formTitle.textContent = "Reset your password";
      formSubtitle.textContent =
        "Enter your email and we'll send you a link to get back in.";
      submitBtn.textContent = "Send reset link";
      switchText.textContent = "Remembered your password?";
      switchModeBtn.textContent = "Back to sign in";
    }
  }

  function isValidEmail(value) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
  }

  function validate() {
    clearErrors();
    let valid = true;

    if (mode === "signup" && nameInput.value.trim().length < 2) {
      nameInput.setAttribute("aria-invalid", "true");
      nameError.textContent = "Please enter your full name.";
      valid = false;
    }

    const email = emailInput.value.trim();
    if (!email) {
      emailInput.setAttribute("aria-invalid", "true");
      emailError.textContent = "Email address is required.";
      valid = false;
    } else if (!isValidEmail(email)) {
      emailInput.setAttribute("aria-invalid", "true");
      emailError.textContent = "Enter a valid email address.";
      valid = false;
    }

    if (mode !== "reset") {
      const password = passwordInput.value;
      if (!password) {
        passwordInput.setAttribute("aria-invalid", "true");
        passwordError.textContent = "Password is required.";
        valid = false;
      } else if (mode === "signup" && password.length < 8) {
        passwordInput.setAttribute("aria-invalid", "true");
        passwordError.textContent = "Use at least 8 characters.";
        valid = false;
      }
    }

    return valid;
  }

  togglePasswordBtn.addEventListener("click", () => {
    const isHidden = passwordInput.type === "password";
    passwordInput.type = isHidden ? "text" : "password";
    eyeIcon.hidden = isHidden;
    eyeOffIcon.hidden = !isHidden;
    togglePasswordBtn.setAttribute("aria-pressed", String(isHidden));
    togglePasswordBtn.setAttribute(
      "aria-label",
      isHidden ? "Hide password" : "Show password"
    );
  });

  forgotBtn.addEventListener("click", () => setMode("reset"));

  switchModeBtn.addEventListener("click", () => {
    setMode(mode === "login" ? "signup" : "login");
  });

  socialGrid.querySelectorAll("[data-provider]").forEach((button) => {
    button.addEventListener("click", () => {
      const provider = button.getAttribute("data-provider");
      showStatus(
        "success",
        `${provider} sign-in clicked. Connect your OAuth endpoint here.`
      );
    });
  });

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    hideStatus();

    if (!validate()) {
      return;
    }

    const originalLabel = submitBtn.textContent;
    submitBtn.disabled = true;
    submitBtn.textContent =
      mode === "login"
        ? "Signing in..."
        : mode === "signup"
          ? "Creating account..."
          : "Sending link...";

    const email = emailInput.value.trim();

    window.setTimeout(() => {
      submitBtn.disabled = false;
      submitBtn.textContent = originalLabel;

      if (mode === "login") {
        showStatus(
          "success",
          `Signed in as ${email} (demo). Hook this form up to your auth API.`
        );
      } else if (mode === "signup") {
        showStatus(
          "success",
          `Account ready for ${email} (demo). Hook this form up to your auth API.`
        );
      } else {
        showStatus(
          "success",
          `If an account exists for ${email}, a reset link has been sent (demo).`
        );
      }
    }, 550);
  });

  setMode("login");
})();
