package tp2.web;

import jakarta.servlet.ServletException;

import tp2.dao.CountryDAO;
import tp2.domain.Country;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import jakarta.json.*;



/**
 * Servlet implementation class PayerServlet
 */
@WebServlet("/CountryServlet/*")
public class CountryServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	CountryDAO countryDAO= new CountryDAO();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CountryServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/json;charset=UTF-8");
		String pathInfo = request.getPathInfo();
		try {
		    if (pathInfo == null ) {
		        // all
		        List<Country> list = countryDAO.get();
		        JsonArrayBuilder jab = Json.createArrayBuilder();

		        for (Country c : list) {
		            jab.add(Json.createObjectBuilder()
		                .add("id", c.id())
		                .add("pays", c.nom())
		            );
		        }

		        JsonArray  arr = jab.build();
		        try (StringWriter sw = new StringWriter();
		        		JsonWriter jw = Json.createWriter(sw)) {

		            jw.writeArray(arr);
		            response.setStatus(HttpServletResponse.SC_OK);
		            response.getWriter().write(sw.toString());
		        }

		    } else {
		        // single
		        String idStr = pathInfo.substring(1);

		        if (idStr.isBlank()) {
		            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Aucune valeur spécifiée");
		            return;
		        }

		        int id = Integer.parseInt(idStr);
		        Country c = countryDAO.get(id);

		        if (c == null) {
		            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Identifiant inexistant");
		            return;
		        }

		        JsonObject jo = Json.createObjectBuilder()
		                .add("id", c.id())
		                .add("pays", c.nom())
		                .build();

		        try (StringWriter sw = new StringWriter();
		             JsonWriter jw = Json.createWriter(sw)) {

		            jw.writeObject(jo);
		            response.setStatus(HttpServletResponse.SC_OK);
		            response.getWriter().write(sw.toString());
		        }
		    }

		} catch (IOException e) {
		    e.printStackTrace();
		    sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());

		} catch (NumberFormatException nfe) {
		    sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
		}

	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 JsonObject body;

	        try (JsonReader reader = Json.createReader(request.getReader())) {
	            body = reader.readObject();
	        } catch (Exception e) {
	            sendError(response, 400, "Données invalides");
	            return;
	        }

	        String name = body.getString("pays", null);
	        if (name == null) {
	            sendError(response, 400, "Données invalides");
	            return;
	        }

	        try {
	            int id = countryDAO.add(name);

	            JsonObject res = Json.createObjectBuilder()
	                    .add("id", id)
	                    .add("pays", name)
	                    .build();

	            response.setStatus(201);
	            response.getWriter().write(res.toString());

	        } catch (Exception e) {
	            sendError(response, 400, "Erreur serveur");
	        }
	}
	
	@Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		JsonObject body;
        try (JsonReader reader = Json.createReader(req.getReader())) {
            body = reader.readObject();
        } catch (Exception e) {
            sendError(resp, 400, "Données invalides");
            return;
        }

        int id = body.getInt("id", -1);
        String newName = body.getString("pays", null);

        if (id < 0 || newName == null) {
            sendError(resp, 400, "Données invalides");
            return;
        }

        try {
            Country old = countryDAO.get(id);
            if (old == null) {
                sendError(resp, 404, "Identifiant inexistant");
                return;
            }

            countryDAO.edit(id, newName);

            JsonObject response = Json.createObjectBuilder()
                    .add("id", id)
                    .add("pays", newName)
                    .build();

            resp.setStatus(200);
            resp.getWriter().write(response.toString());

        } catch (Exception e) {
            sendError(resp, 400, "Erreur serveur");
        }
	}
	@Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || "/".equals(pathInfo)) {
            sendError(resp, 400, "Aucune valeur spécifiée");
            return;
        }

        try {
            int id = Integer.parseInt(pathInfo.substring(1));

            Country c = countryDAO.get(id);
            if (c == null) {
                sendError(resp, 404, "Identifiant inexistant");
                return;
            }

            countryDAO.delete(id);

            JsonObject response = Json.createObjectBuilder()
                    .add("id", c.id())
                    .add("pays", c.nom())
                    .add("supprime", true)
                    .build();

            resp.setStatus(200);
            resp.getWriter().write(response.toString());

        } catch (Exception e) {
            sendError(resp, 400, "Erreur serveur");
        }
    }

	
	private void sendError(HttpServletResponse resp, int code, String msg) throws IOException {
        resp.setStatus(code);
        JsonObject jo = Json.createObjectBuilder()
                .add("erreur", msg)
                .build();
        resp.getWriter().write(jo.toString());
    }

}
