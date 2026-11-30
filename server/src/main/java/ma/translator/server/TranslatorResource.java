package ma.translator.server;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("translator")
@Produces(MediaType.APPLICATION_JSON + ";charset=UTF-8")
public class TranslatorResource {

    public TranslatorResource() { super(); }

    // URI: http://localhost:8080/server-1.0-SNAPSHOT/restapi/translator/translate?text=Hello
    @GET
    @Path("translate")
    public Translator translateGet(@QueryParam("text") String text) {
        return new Translator(text, new GeminiClient().translateToDarija(text));
    }

    // URI: POST http://localhost:8080/server-1.0-SNAPSHOT/restapi/translator/translate
    // Body: {"text": "Hello"}
    @POST
    @Path("translate")
    @Consumes(MediaType.APPLICATION_JSON)
    public Translator translatePost(Translator request) {
        request.setTranslation(new GeminiClient().translateToDarija(request.getText()));
        return request;
    }
}
