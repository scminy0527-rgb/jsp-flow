# MVC2 패턴으로 로그인 기능 구현하기 (JSP + MyBatis)

> 로그인 페이지에서 이메일과 비밀번호를 입력하고 로그인 버튼을 눌렀을 때, 내부에서 어떤 일이 일어나는지 구현 순서를 따라가며 정리했습니다.

---

## 들어가며

Firebase를 사용하면 `FirebaseAuth.signInWithEmailAndPassword()` 한 줄로 로그인이 끝났다.
실패 처리, 세션 관리, 중복 체크... 모두 Firebase가 내부적으로 처리해줬기 때문이다.

이번에는 그 내부 동작을 직접 구현해보았다.
**DB 쿼리 → DAO → Controller → FrontController**로 이어지는 MVC2 패턴으로.

---

## 전체 구현 순서 (숲 먼저 보기)

코드를 바로 작성하기 전에 어떤 파일을 어떤 순서로 만들어야 하는지를 먼저 정리했다.

```
1. web.xml            → 서블릿 등록
2. memberMapper.xml   → SQL 쿼리 작성
3. config.xml         → MyBatis에 mapper 등록
4. MemberDAO          → DB 접근 메서드 정의
5. MemberLoginOkController → 로그인 검증 로직 구현
6. MemberFrontController   → login-ok 타겟에 Controller 연결
```

---

## 1. web.xml — 서블릿 등록

`MemberFrontController`는 `*.member` 패턴의 모든 요청을 받아서 처리하는 **프론트 컨트롤러(Front Controller)** 역할의 서블릿이다.
서블릿이 동작하려면 `web.xml`에 먼저 등록되어야 한다.

```xml
<servlet>
    <servlet-name>MemberFrontController</servlet-name>
    <servlet-class>com.app.member.MemberFrontController</servlet-class>
</servlet>

<servlet-mapping>
    <servlet-name>MemberFrontController</servlet-name>
    <url-pattern>*.member</url-pattern>
</servlet-mapping>
```

이렇게 하면 `login.member`, `join.member`, `login-ok.member` 등 `.member`로 끝나는 모든 URI 요청이 `MemberFrontController`로 전달된다.

---

## 2. memberMapper.xml — SQL 쿼리 작성

로그인 기능에는 두 가지 쿼리가 필요하다.

> 쿼리는 DBeaver 등의 SQL 클라이언트에서 먼저 작성하고 테스트한 뒤 가져오면 실수를 줄일 수 있다.

### 쿼리 1 — 이메일 존재 여부 확인

```xml
<select id="existsByMemberEmail" parameterType="String" resultType="int">
    SELECT COUNT(*) IS_EXISTS
    FROM TBL_MEMBER
    WHERE MEMBER_EMAIL = #{memberEmail}
</select>
```

`COUNT(*)`를 사용하기 때문에 결과는 항상 `0` 또는 `1`(이상)이 반환된다.
`0`이면 가입되지 않은 이메일이다.

### 쿼리 2 — 이메일 + 비밀번호로 회원 조회

```xml
<select id="selectByMemberEmailAndMemberPassword" parameterType="MemberVO" resultType="MemberVO">
    SELECT ID, MEMBER_EMAIL, MEMBER_PASSWORD, MEMBER_NAME
    FROM TBL_MEMBER
    WHERE MEMBER_EMAIL = #{memberEmail}
      AND MEMBER_PASSWORD = #{memberPassword}
</select>
```

`WHERE` 절에 이메일과 비밀번호를 함께 넣는다.
비밀번호가 일치하면 해당 회원의 row가 반환되고, 틀리면 아무것도 반환되지 않는다.

---

## 3. config.xml — MyBatis에 mapper 등록

작성한 `memberMapper.xml`을 MyBatis가 인식하려면 `config.xml`의 `<mappers>` 블록에 등록해야 한다.

```xml
<mappers>
    <mapper resource="com/app/mybatis/mapper/memberMapper.xml" />
</mappers>
```

등록하지 않으면 DAO에서 해당 쿼리를 호출해도 찾지 못한다.

---

## 4. MemberDAO — DB 접근 메서드 정의

복잡한 DB 접근 작업은 **DAO(Data Access Object)** 가 담당한다.
원래 전통적인 방식이라면 DAO 내부에 SQL 쿼리가 직접 들어가지만, **MyBatis** 프레임워크를 사용하면 쿼리를 XML 파일로 분리할 수 있다.
덕분에 Java 파일에는 Java 코드만, XML 파일에는 SQL만 존재하게 된다.

```java
// 이메일 존재 여부 확인 (0: 없음, 1 이상: 있음)
public int existsByMemberEmail(String memberEmail) {
    return sqlSession.selectOne("member.existsByMemberEmail", memberEmail);
}

// 이메일 + 비밀번호로 회원 조회 (없으면 null → Optional로 감쌈)
public Optional<MemberVO> findMemberByMemberEmailAndMemberPassword(MemberVO memberVO) {
    return Optional.ofNullable(
        sqlSession.selectOne("member.selectByMemberEmailAndMemberPassword", memberVO)
    );
}
```

`Optional.ofNullable()`을 사용하는 이유는 쿼리 결과가 없을 때 `null` 대신 `Optional.empty()`를 반환해서, 이후 코드에서 `NullPointerException` 없이 안전하게 처리하기 위해서다.

---

## 5. MemberLoginOkController — 로그인 검증 로직 구현

`MemberFrontController`로 들어온 요청 중 `login-ok` 타겟을 처리하는 컨트롤러다.
로그인 검증은 정적인 페이지를 반환하는 단순한 작업이 아니라 DB에 접근하는 복잡한 작업이므로, DAO를 직접 사용한다.

이 컨트롤러는 `Action` 인터페이스를 구현하며, 실행 결과로 반드시 `Result` 객체를 반환해야 한다.
`Result`에는 다음 두 가지 정보가 담긴다.

- **경로(path)**: 다음에 이동할 URL
- **이동 방식**: 포워드(forward) 또는 리다이렉트(redirect)

### 로그인 검증 흐름

```
1. 이메일 존재 여부 확인
   └─ 없으면 → login 페이지로 리다이렉트 (flag=memberEmail)

2. 이메일 + 비밀번호로 회원 조회
   └─ 조회 결과 없으면 → login 페이지로 리다이렉트 (flag=memberPassword)

3. 조회 성공 → 세션에 회원 정보 저장 → 마이페이지로 리다이렉트
```

```java
public Result excute(HttpServletRequest req, HttpServletResponse resp)
        throws IOException, ServletException {

    Result result = new Result();
    MemberDAO memberDAO = new MemberDAO();
    MemberVO memberVO = new MemberVO();
    HttpSession session = req.getSession();

    String memberEmail = req.getParameter("memberEmail");
    String memberPassword = req.getParameter("memberPassword");

    memberVO.setMemberEmail(memberEmail);
    memberVO.setMemberPassword(memberPassword);

    // 1단계: 이메일 존재 여부 확인
    if (memberDAO.existsByMemberEmail(memberEmail) == 0) {
        result.setRedirect(true);
        result.setPath("/flow/login.member?flag=memberEmail");
        return result;
    }

    // 2단계: 비밀번호 일치 여부 확인
    Optional<MemberVO> foundMember =
        memberDAO.findMemberByMemberEmailAndMemberPassword(memberVO);

    if (!foundMember.isPresent()) {
        result.setRedirect(true);
        result.setPath("/flow/login.member?flag=memberPassword");
        return result;
    }

    // 3단계: 로그인 성공 → 세션 저장 후 마이페이지 이동
    MemberVO loginMember = foundMember.get();
    session.setAttribute("memberEmail", loginMember.getMemberEmail());

    result.setRedirect(true);
    result.setPath("/flow/my-page.member");
    return result;
}
```

### 왜 리다이렉트를 사용하는가?

`login-ok`는 로그인 버튼을 눌렀을 때만 실행되어야 한다.
만약 포워드 방식을 사용하면 로그인 성공 후 새로고침을 할 때마다 동일한 `POST` 요청이 재전송되어 의도치 않게 로그인 요청이 반복된다.
리다이렉트를 사용하면 브라우저가 새로운 `GET` 요청을 보내게 되므로, `login-ok` 처리는 단 한 번만 실행되고 기존 요청은 사라진다.
이 패턴을 **PRG(Post-Redirect-Get)** 패턴이라고 한다.

### flag 쿼리 파라미터 활용

로그인 실패 시 로그인 페이지로 리다이렉트될 때 URL에 `flag` 쿼리 파라미터를 붙인다.

```
/flow/login.member?flag=memberEmail     → 존재하지 않는 이메일
/flow/login.member?flag=memberPassword  → 비밀번호 불일치
/flow/login.member                      → 최초 진입 (flag 없음)
```

로그인 페이지(JSP)에서는 `flag` 값을 읽어 상황에 맞는 에러 메시지를 출력한다.
이를 통해 같은 URL(`login.member`)이라도 최초 진입인지, 로그인 실패 후 돌아온 건지를 구분할 수 있다.

---

## 6. MemberFrontController — login-ok 타겟 연결

`MemberFrontController`는 URI를 파싱해서 `target` 변수를 추출하고, 해당 타겟에 맞는 컨트롤러를 실행한다.
이후 컨트롤러가 반환한 `Result` 객체를 읽어 포워드 또는 리다이렉트를 일괄 처리한다.

```java
String target = req.getRequestURI()
    .replace(req.getContextPath() + "/", "")
    .split("\\.")[0];  // "login-ok.member" → "login-ok"

Result result = null;

if (target.equals("login")) {
    result = new MemberLoginController().excute(req, resp);
} else if (target.equals("login-ok")) {
    result = new MemberLoginOkController().excute(req, resp);
}
// ... 그 외 타겟들

// 결과에 따라 포워드 또는 리다이렉트 일괄 처리
if (result != null) {
    if (result.isRedirect()) {
        resp.sendRedirect(result.getPath());
    } else {
        req.getRequestDispatcher(result.getPath()).forward(req, resp);
    }
}
```

각 컨트롤러가 직접 응답을 처리하지 않고 `Result`만 반환하는 이유는,
**응답 처리 책임을 FrontController 한 곳으로 집중**시켜 일관성을 유지하기 위해서다.

---

## 최종 요청 흐름 정리

```
브라우저
  │
  │ POST /flow/login-ok.member
  ▼
MemberFrontController (서블릿, *.member 요청 수신)
  │  target = "login-ok"
  ▼
MemberLoginOkController.execute()
  │
  ├─ MemberDAO.existsByMemberEmail()
  │    └─ memberMapper.xml → SELECT COUNT(*) ...
  │
  ├─ MemberDAO.findMemberByMemberEmailAndMemberPassword()
  │    └─ memberMapper.xml → SELECT ... WHERE email AND password
  │
  └─ Result 반환 (경로 + 이동 방식)
       │
       ▼
MemberFrontController → sendRedirect() or forward()
  │
  ▼
브라우저 (마이페이지 or 로그인 페이지)
```

---

## 마치며

Firebase Auth를 사용할 때는 보이지 않았던 것들이 직접 구현하면서 비로소 보이게 됐다.

- 이메일 확인 쿼리와 비밀번호 확인 쿼리를 **분리해서 2번 호출**하는 이유
- 리다이렉트가 단순한 페이지 이동이 아닌 **PRG 패턴**으로서 요청을 끊어내는 역할을 한다는 것
- `flag` 쿼리 파라미터 하나로 서버가 클라이언트에게 **상태 힌트**를 전달하는 방식

MVC2 패턴은 처음에는 파일이 많아서 복잡해 보이지만, 각 레이어의 역할을 명확히 이해하면 오히려 변경과 확장이 쉬운 구조라는 걸 느꼈다.
