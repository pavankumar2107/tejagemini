class Properties {
    public static base_uri = BASE_URI;

    public static getBaseUri(): string {
    	let base_uri = Properties.base_uri.replace(new RegExp("^https://dev-credit-services.charter.com:9042"), ""); // ewwy debug things
	    base_uri = base_uri.replace(new RegExp("^https://localhost:9042"), "");
    	return base_uri;
    }
}
export default Properties;