<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%> <%@ taglib uri="http://java.sun.com/jsp/jstl/core"
prefix="c" %>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <title>상품 상세 정보</title>
  </head>
  <body>
    <h1>상품 정보</h1>
    <table border="1" id="productTable">
      <tr>
        <th>id</th>
        <th>상품명</th>
        <th>상품 가격</th>
        <th>상품 재고</th>
      </tr>
      <tr>
        <td><c:out value="${product.id}"></c:out></td>
        <td><c:out value="${product.productName}"></c:out></td>
        <td><c:out value="${product.productPrice}"></c:out></td>
        <td><c:out value="${product.productStock}"></c:out></td>
      </tr>
    </table>
    <div>
      <a href="/flow/update.product?id=${product.id}">상품 수정</a>
    </div>
    <div>
      <a href="/flow/delete-ok.product?id=${product.id}">상품 삭제</a>
    </div>
  </body>
  <script type="text/javascript">
    console.log(`${product}`);
    const products = JSON.parse(`${products}`);
    const orderForm = document.querySelector("#productTable");
  </script>
</html>
