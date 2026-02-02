const webpack = require("webpack");
const yaml = require("js-yaml");
const fs   = require("fs");
const path = require("path");
const xml = require("xml2js");
const HtmlWebpackPlugin = require("html-webpack-plugin");
const CopyWebpackPlugin = require("copy-webpack-plugin");

let app_yaml_path = "/../resources/application.yaml";

if (process.env.IS_DEV_MODE == "true") {
	app_yaml_path = "/../resources/dev-application.yaml";
}

if (process.env.IS_DUAL_MODE == "true") {
	app_yaml_path = "/../resources/dual-application-LOCAL.yaml";
}

const app_pom_path = path.join(__dirname, "/../../../pom.xml");
const base_uri = yaml.safeLoad(fs.readFileSync(__dirname + app_yaml_path, "utf8"))["credit-services-frontend"]["credit-services-frontend-base-uri"].replace(/\/+$/, "");

var parsedVersion = "";
xml.parseString((fs.readFileSync(app_pom_path, "UTF-8")), function(err, version) {
	parsedVersion = version.project.version;
});

console.debug("BASE_URI", base_uri);
console.debug("APP YAML PATH", app_yaml_path);
console.debug("ENV", process.env);
console.debug("parsePom", parsedVersion);
console.debug("pom path", app_pom_path);

module.exports = {
	output : {
		path : path.resolve(__dirname , "../resources/frontend/"),
		filename: "bundle.js",
		publicPath: process.env.IS_DUAL_MODE == "true" && "/" || `${base_uri}/`
	},
	
	devtool: "source-map",
	devServer: {
		historyApiFallback: true,
		disableHostCheck: true,
		proxy: {
			"/api": {
				target: {
					host: "localhost",
					protocol: "http",
					port: "8081"
				}
			}
		}
	},

	resolve: {
		// Add ".ts" and ".tsx" as resolvable extensions.
		extensions: [".ts", ".tsx", ".js", ".jsx"],
		modules: ["src", "node_modules"]
	},

	module : {
		rules : [
			{ // this allows the webpack to import application.yaml
				test: /\.ya?ml$/,
				use: "js-yaml-loader",
			},
			{ // this allows the webpack to import package.json
				test: /\.json$/,
				loader: "json"
			},
			{
				test : /\.(js)$/,
				use: "babel-loader"
			},
			{
				test : /\.css$/,
				use: ["style-loader", "css-loader"]
			},
			{
				test: /\.s[ac]ss$/,
				use: [
					"style-loader",
					"css-loader",
					"sass-loader"
				]
			},
			{
				test: /\.ts(x?)$/,
				exclude: /node_modules/,
				use: [{loader: "ts-loader"}]
			},
			{
				enforce: "pre",
				test: /\.js$/,
				loader: "source-map-loader"
			},
			{
				test: /\.(eot|ttf|otf|woff|woff2)$/,
				loader: "file-loader"
			},
			{
				test: /\.svg$/i,
				loader: "file-loader"
			},
			{
				test: /\.(jpe?g|png|gif)$/i,
				use: [
					"file-loader?hash=sha512&digest=hex&name=[hash].[ext]",
					{
						loader: "image-webpack-loader?bypassOnDebug&optimizationLevel=7&interlaced=false",
						options: {
							mozjpeg: {
								progressive: true,
							},
							gifsicle: {
								interlaced: false,
							},
							optipng: {
								optimizationLevel: 4,
							},
							pngquant: {
								quality: [0.70, 0.90],
								speed: 3,
							}
						}
					}
				],
				exclude: /node_modules/
			}
		]
	},
	
	mode: "development",
	
	plugins : [
		new webpack.DefinePlugin({
			BASE_URI: JSON.stringify(base_uri),
			VERSION: JSON.stringify(parsedVersion),
			IS_DEV_MODE: JSON.stringify(process.env.IS_DEV_MODE || "false"),
			IS_DUAL_MODE: JSON.stringify(process.env.IS_DUAL_MODE || "false")
		}),

		new HtmlWebpackPlugin ({
			template : "src/index.html"
		}),

		new CopyWebpackPlugin({
			patterns: [
				{ from: "public", to: "public" }
			]
		})
	]
};
