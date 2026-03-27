<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%> <%@ taglib uri="http://java.sun.com/jsp/jstl/core"
prefix="c" %>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <title>상품 목록</title>
  </head>
  <body>
    <table id="product-table" border="1">
      <tr>
        <th>선택</th>
        <th>상품번호</th>
        <th>상품명</th>
        <th>상품가격</th>
        <th>상품재고</th>
      </tr>
    </table>
    <hr />

    <!-- 사용자가 주문을 하고자 하는 상품을 모아놓은거 -->
    <form id="order-form" method="post" action="order-ok.order">
      <h2>주문 정보</h2>
      <table id="order-table">
        <tr>
          <th>상품명</th>
          <th>상품가격</th>
          <th>주문수량</th>
        </tr>
      </table>
      <button id="order-button" type="button" style="display: none">
        주문 하기
      </button>
    </form>
  </body>
  <script type="text/javascript">
    const products = JSON.parse(`${products}`);
    const orderForm = document.querySelector("#order-form");
    const productTable = document.querySelector("#product-table");

    products.forEach(({ id, productName, productPrice, productStock }) => {
      productTable.innerHTML +=
        "<tr>" +
        "<td>" +
        "<input name= 'productId' type = 'checkbox' value='" +
        id +
        "' />" +
        "</td>" +
        "<td>" +
        id +
        "</td>" +
        "<td>" +
        productName +
        "</td>" +
        "<td>" +
        productPrice +
        "</td>" +
        "<td>" +
        productStock +
        "</td>" +
        "</tr>";
    });

    const orderTable = document.querySelector("#order-table");
    const inputs = document.querySelectorAll("#product-table input");
    const orderButton = document.querySelector("#order-button");

    // input 싹 다 가져와서 체크상태 검사
    inputs.forEach((input) => {
      input.addEventListener("change", (e) => {
        const orderId = e.target.value;
        const selectProduct = products.find(
          (product) => product.id === Number(orderId),
        );
        const { id, productName, productPrice, productStock } = selectProduct;
        console.log(selectProduct);

        if (e.target.checked) {
          const tr = document.createElement("tr");
          tr.id = "order-row-" + id;
          tr.innerHTML =
            "<td>" +
            productName +
            "</td>" +
            "<td>" +
            productPrice +
            "</td>" +
            "<td><input name='productCount' type='number' value='1' /></td>";
          "<td><input name='productId' type='hidden' value='" +
            id +
            "' /></td>" +
            orderTable.appendChild(tr);
          orderButton.style.display = "block";
        } else {
          const tr = document.querySelector("#order-row-" + id);
          if (tr) tr.remove();
          if (orderTable.querySelectorAll("tr").length <= 1) {
            orderButton.style.display = "none";
          }
        }
      });
    });

    // 버튼을 눌렀을 때 주문 수량이 0 이거나, 재고보다 구매 수량이 많은 경우 요청 안함
  </script>
</html>
