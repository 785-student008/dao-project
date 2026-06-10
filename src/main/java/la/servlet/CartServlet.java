package la.servlet;

import java.io.IOException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import la.bean.CartBean;
import la.bean.ItemBean;
import la.dao.DAOException;
import la.dao.ItemDAO;

@WebServlet("/CartServlet")
public class CartServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, 
          HttpServletResponse response) throws ServletException, IOException {
        try {
            // パラメータの解析
            String action = request.getParameter("action");
            if (action == null || action.length() == 0 || action.equals("show")) {
                // showまたはパラメータなしの場合はカートページを表示
                gotoPage(request, response, "/cart.jsp");
            } else if (action.equals("add")) {
                // addはカートに追加処理
                int code = Integer.parseInt(request.getParameter("item_code"));
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                HttpSession session = request.getSession(true);
                //引数trueは引数なしと同じ
                CartBean cart = (CartBean)session.getAttribute("cart");
                //object型だからキャストがいる
                if (cart == null) { // 初めてのクライアントの場合はカートを作成する
                    cart = new CartBean();
                    session.setAttribute("cart", cart);
                }
                // 商品コードの商品を取得する
                ItemDAO dao = new ItemDAO();
                ItemBean bean = dao.findByPrimaryKey(code);
                // カートに追加する
                cart.addCart(bean, quantity);
                gotoPage(request, response, "/cart.jsp");
                
            } else if (action.equals("delete")) {
                // deleteはカートから削除処理
                HttpSession session = request.getSession(false);
                if (session == null) { // セッションオブジェクトなし
                    request.setAttribute("message",
			"セッションが切れています。もう一度トップページより操作してください。");
                    gotoPage(request, response, "/errInternal.jsp");
                    return;
                }
                CartBean cart = (CartBean)session.getAttribute("cart");
                if (cart == null) { // カートがない
                    request.setAttribute("message", "正しく操作してください。");
                    gotoPage(request, response, "/errInternal.jsp");
                    return;
                }
                int code = Integer.parseInt(request.getParameter("item_code"));
                cart.deleteCart(code);
                gotoPage(request, response, "/cart.jsp");
            } else { 
                //actionの値が不正
                request.setAttribute("message", "正しく操作してください。");
                gotoPage(request, response, "/errInternal.jsp");
            }
        } catch (DAOException e) {
            e.printStackTrace();
            request.setAttribute("message", "内部エラーが発生しました。");
            gotoPage(request, response, "/errInternal.jsp");
        }
    }

    private void gotoPage(HttpServletRequest request,
			HttpServletResponse response, String page) throws ServletException,
			IOException {
        RequestDispatcher rd = request.getRequestDispatcher(page);
        rd.forward(request, response);
    }

    protected void doPost(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}