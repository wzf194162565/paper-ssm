package com.zhixu;

import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import static com.zhixu.Main.string;

@RestController
@RequestMapping("/api")
class AuthController {
    private final AccountRegistry accounts;
    private final SessionService sessions;
    private final SmtpMailer mailer;
    private final RecoveryCodes registrationCodes, recoveryCodes;
    AuthController(AccountRegistry accounts,SessionService sessions,SmtpMailer mailer) {
        this.accounts=accounts;this.sessions=sessions;this.mailer=mailer;
        registrationCodes=new RecoveryCodes(mailer::sendRegistrationCode);recoveryCodes=new RecoveryCodes(mailer::sendCode);
    }
    @GetMapping("/session")
    void session(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);

                SessionService.Session session = sessions.session(ex);
                ex.json( 200, Map.ofEntries(Map.entry("initialized",accounts.initialized()),Map.entry("authenticated",session!=null),Map.entry("username",session==null?"":session.store().username()),Map.entry("csrf",session==null?"":session.csrf()),Map.entry("storage",accounts.storageType()),Map.entry("recoveryEmail",session==null?"":accounts.recoveryEmail(session.store().username())),Map.entry("fileMaxBytes",AttachmentService.maxBytes()),Map.entry("customerReceiptTotalsSupported",true),Map.entry("customerReceiptsSupported",true),Map.entry("writerPaymentsSupported",true),Map.entry("terminationSupported",true),Map.entry("publicationFeesSupported",true))); return;
            
    }
    @PostMapping("/register/code")
    void registrationCode(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);

                Map<String,Object> body=ex.body();
                String username=Vault.validateUsername(string(body,"username")),email=AccountRegistry.registrationEmail(string(body,"email"));
                if(!mailer.configured())throw new ApiException(503,"邮箱验证码服务尚未配置，请联系管理员");
                synchronized(accounts) {
                    accounts.requireRegistrationAvailable(username);
                    registrationCodes.send(username,email,ex.ip(),true);
                }
                ex.json(200,Map.of("message","注册验证码已发送至 QQ 邮箱，请查收。","retryAfter",60));return;
            
    }
    @PostMapping("/register")
    void register(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);

                sessions.throttle(ex);Map<String,Object> body=ex.body();
                String username=Vault.validateUsername(string(body,"username")),password=string(body,"password"),email=AccountRegistry.registrationEmail(string(body,"email"));
                Vault.validatePassword(password);
                synchronized(accounts) {
                    accounts.requireRegistrationAvailable(username);
                    registrationCodes.consume(username,email,string(body,"code"),ex.ip());
                    accounts.register(username,password,email);registrationCodes.invalidate(username);
                    sessions.successfulLogin(ex);
                }
                ex.json(200,Map.of("ok",true,"username",username,"message","注册成功，请使用账号和密码登录。"));return;
            
    }
    @PostMapping({"/setup","/login"})
    void login(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
String path=request.getRequestURI();

                sessions.throttle(ex);
                Map<String, Object> credentials = ex.body();
                String username = string(credentials, "username"), password = string(credentials, "password");
                // Keep credential verification and session issuance atomic with password changes.
                synchronized (accounts) {
                    if(path.equals("/api/login")&&!accounts.initialized()) {
                        ex.json(409,Map.of("error","当前没有可登录的账号，请先点击“注册”创建账号。","code","REGISTRATION_REQUIRED","initialized",false,"authenticated",false));return;
                    }
                    ApplicationStore store = switch (path) {
                        case "/api/login" -> accounts.login(username, password);
                        default -> accounts.setup(username, password);
                    };
                    sessions.successfulLogin(ex);
                    ex.json( 200, Map.of("csrf", sessions.newSession(ex, store), "username", store.username(),"recoveryEmail",accounts.recoveryEmail(store.username())));
                }
                return;
            
    }
    @PostMapping("/password-reset/code")
    void recoveryCode(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);

                Map<String,Object> body=ex.body();
                String username=Vault.validateUsername(string(body,"username")),email=SmtpMailer.email(string(body,"email"));
                if(!mailer.configured())throw new ApiException(503,"邮箱验证码服务尚未配置，请联系管理员");
                synchronized(accounts) {
                    String bound="";
                    try { bound=accounts.recoveryEmail(username); } catch(ApiException error){if(error.status!=404)throw error;}
                    recoveryCodes.send(username,email,ex.ip(),email.equals(bound));
                }
                ex.json(200,Map.of("message","如果账号与绑定邮箱匹配，验证码将发送至该邮箱，请查收。","retryAfter",60));return;
            
    }
    @PostMapping("/password-reset")
    void resetPassword(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);

                Map<String,Object> body=ex.body();
                String username=Vault.validateUsername(string(body,"username")),email=SmtpMailer.email(string(body,"email")),next=string(body,"newPassword");
                Vault.validatePassword(next);
                synchronized(accounts) {
                    recoveryCodes.consume(username,email,string(body,"code"),ex.ip());
                    if(!email.equals(accounts.recoveryEmail(username)))throw new ApiException(400,"验证码不正确或已失效，请重新获取");
                    ApplicationStore store=accounts.resetPassword(username,next);sessions.invalidateSessions(store);recoveryCodes.invalidate(username);
                }
                ex.json(200,Map.of("ok",true));return;
            
    }
    @GetMapping("/account/recovery-email")
    void recoveryEmail(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
ApplicationStore vault=sessions.requireStore(ex);

                ex.json(200,Map.of("email",accounts.recoveryEmail(vault.username())));return;
            
    }
    @PostMapping("/password")
    void changePassword(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
SessionService.Session session=sessions.session(ex);
ApplicationStore vault=sessions.requireStore(ex);

                sessions.throttle(ex);
                Map<String, Object> body = ex.body();
                synchronized (accounts) {
                    if (sessions.session(ex) != session) throw new ApiException(401, "登录已失效，请重新登录");
                    vault.changePassword(string(body, "currentPassword"), string(body, "newPassword"));
                    recoveryCodes.invalidate(vault.username());
                    sessions.invalidateSessions(vault);
                    ex.json( 200, Map.of("csrf", sessions.newSession(ex, vault)));
                }
                return;
            
    }

    @PostMapping("/logout") void logout(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response); sessions.logout(ex); ex.json(200,Map.of("ok",true));
    }
}
