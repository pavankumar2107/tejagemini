declare module "*.png";
declare module "*.svg";
declare module "*.json" {
    const value: any;
    export default value;
}
declare const BASE_URI: string;
declare const VERSION: string;
declare const IS_DEV_MODE: string;
declare const IS_DUAL_MODE: string;