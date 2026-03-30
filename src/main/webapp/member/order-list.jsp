<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>나의 주문 내역 조회</title>
</head>
<body>
	<table border="1">
		<tr>
			<th>주문 번호</th>
			<th>주문 상품</th>
			<th>주문 수량</th>
			<th>주문 총액</th>
			<th>주문 이름</th>
			<th>삭제 버튼</th>
		</tr>
		
		<c:forEach var="order" items="${orders}">
			<tr>
				<td><c:out value="${order.id}" escapeXml="true"></c:out> </td>
				<td><c:out value="${order.productName}" escapeXml="true"></c:out> </td>
				<td><c:out value="${order.orderCount}" escapeXml="true"></c:out> </td>
				<td><c:out value="${order.totalPrice}" escapeXml="true"></c:out> </td>
				<td><c:out value="${order.memberName}" escapeXml="true"></c:out> </td>
				<td><a href="cancel-ok.order?id=${order.id}">삭제</a></td>
			</tr>
		</c:forEach>
	</table>
</body>
<script type="text/javascript">
	console.log(`${orders}`)
</script>
</html>