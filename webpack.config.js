import fs from "fs";
import MiniCssExtractPlugin from "mini-css-extract-plugin";
import path from "path";
import { fileURLToPath } from "url";

const dirname = path.dirname(fileURLToPath(import.meta.url));

// One bundle per top-level .js file in src/main/js (lib/ holds shared modules, not entries).
const entries = {};
fs.readdirSync("./src/main/js/")
  .filter(name => name.endsWith(".js"))
  .forEach(name => {
    entries[name.replace(/\.js$/, "")] = `./src/main/js/${name}`;
  });

export default {
  entry: entries,
  mode: "development",
  devtool: "source-map",
  output: {
    filename: "bundle-[name].js",
    path: path.resolve(dirname, "src/main/resources/static/js"),
    clean: false,
  },
  plugins: [
    new MiniCssExtractPlugin({ filename: "../css/bundle-[name].css" }),
  ],
  module: {
    rules: [
      {
        test: /\.s?css$/i,
        use: [
          MiniCssExtractPlugin.loader,
          "css-loader",
          {
            loader: "sass-loader",
            options: {
              sassOptions: { quietDeps: true, silenceDeprecations: ["import"] },
            },
          },
        ],
      },
      {
        test: /\.(png|svg|jpe?g|gif|woff2?|eot|ttf|otf)$/i,
        type: "asset",
      },
    ],
  },
};
