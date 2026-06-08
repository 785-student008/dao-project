package la.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import la.bean.ItemBean;
import la.dao.DAOException;
import la.dao.ItemDAO2;

@WebServlet("/ItemServlet2")
public class ItemServlet2 extends HttpServlet {
	List<ItemBean> list = new ArrayList<>();
	protected void doGet(HttpServletRequest request,
			HttpServletResponse response) throws ServletException, IOException {
		try {
			request.setCharacterEncoding("UTF-8");//文字設定
			// パラメータの解析
			String action = request.getParameter("action");
			// モデルのDAOを生成
			ItemDAO2 dao = new ItemDAO2();
			// パラメータなしの場合は全レコード表示
			if (action == null || action.length() == 0) {
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			} 
			// addは追加
			else if (action.equals("add")) {
				String name = request.getParameter("name");
				int price = Integer.parseInt(request.getParameter("price"));
				dao.addItem(name, price);
				// 追加後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// sortはソート
			else if (action.equals("sort")) {
				String priceb = request.getParameter("pricebot");
				String pricet = request.getParameter("pricetop");
				String name = request.getParameter("name");
				String key = request.getParameter("key");
				
				if(key.equals("price_asc")) {
					list = dao.sortPrice(true);
				} else {
					list = dao.sortPrice(false);
				}
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				request.setAttribute("inputname", name);
				request.setAttribute("inputtop", pricet);
				request.setAttribute("inputbot", priceb);
				gotoPage(request, response, "/showItem2.jsp");
			}
			// searchは検索
			else if (action.equals("search")) {
				
				String priceb = request.getParameter("pricebot");
				String pricet = request.getParameter("pricetop");
				String name = request.getParameter("name");
				
				if(pricet.equals("")&&priceb.equals("")){
					if(name.equals("")) {
						request.setAttribute("items", dao.findAll());
						gotoPage(request, response, "/showItem2.jsp");
					}else {
						list = dao.findByPrice4(name);
						request.setAttribute("items", list);
						request.setAttribute("inputname", name);
						gotoPage(request, response, "/showItem2.jsp");
					}
				}else if( pricet.equals("") ) {
					
					if(name.equals("")) {
						int pricebot = Integer.parseInt(request.getParameter("pricebot"));
						list = dao.findByPrice3(pricebot);
						// Listをリクエストスコープに入れてJSPへフォーワードする
						request.setAttribute("items", list);
						request.setAttribute("inputbot", pricebot);
						gotoPage(request, response, "/showItem2.jsp");
					}else {
						int pricebot = Integer.parseInt(request.getParameter("pricebot"));
						List<ItemBean>list = dao.findByPrice5(name,pricebot);
						request.setAttribute("items", list);
						request.setAttribute("inputname", name);
						request.setAttribute("inputbot", pricebot);
						gotoPage(request, response, "/showItem2.jsp");
					}
	
				}else if( priceb.equals("") ) {
					
					if(name.equals("")) {
						int pricetop = Integer.parseInt(request.getParameter("pricetop"));
						List<ItemBean>list = dao.findByPrice(pricetop);
						// Listをリクエストスコープに入れてJSPへフォーワードする
						request.setAttribute("items", list);
						request.setAttribute("inputtop", pricetop);
						gotoPage(request, response, "/showItem2.jsp");
					}else {
						int pricetop = Integer.parseInt(request.getParameter("pricetop"));
						List<ItemBean>list = dao.findByPrice6(name,pricetop);
						request.setAttribute("items", list);
						request.setAttribute("inputname", name);
						request.setAttribute("inputtop", pricetop);
						gotoPage(request, response, "/showItem2.jsp");
					}

				}else {
					
					if(name.equals("")) {
						int pricebot = Integer.parseInt(request.getParameter("pricebot"));
						int pricetop = Integer.parseInt(request.getParameter("pricetop"));
						List<ItemBean>list = dao.findByPrice2(pricebot,pricetop);
						// Listをリクエストスコープに入れてJSPへフォーワードする
						request.setAttribute("items", list);
						gotoPage(request, response, "/showItem2.jsp");
					}else {
						int pricebot = Integer.parseInt(request.getParameter("pricebot"));
						int pricetop = Integer.parseInt(request.getParameter("pricetop"));
						List<ItemBean>list = dao.findByPrice7(name,pricebot,pricetop);
						request.setAttribute("items", list);
						request.setAttribute("inputname", name);
						request.setAttribute("inputtop", pricetop);
						request.setAttribute("inputbot", pricebot);
						gotoPage(request, response, "/showItem2.jsp");
					}
					
					
				}
			}
				// deleteは削除
			else if (action.equals("delete")) {
				int code = Integer.parseInt(request.getParameter("code"));
				dao.deleteByPrimaryKey(code);
				// 削除後、全レコード表示
				List<ItemBean> list = dao.findAll();
				// Listをリクエストスコープに入れてJSPへフォーワードする
				request.setAttribute("items", list);
				gotoPage(request, response, "/showItem2.jsp");
			} else {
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