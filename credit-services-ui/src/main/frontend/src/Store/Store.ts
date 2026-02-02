import { configureStore } from "@reduxjs/toolkit";
import MainResearchReducer from "./MainResearchReducer";
import RefundModalReducer from "./RefundModalReducer";
import OptimizedResearchReducer from "./OptimizedResearchReducer";

export type SiteState = {
	mainResearch: ReturnType<typeof MainResearchReducer>;
	refundModalData: ReturnType<typeof RefundModalReducer>;
	optimizedResearch: ReturnType<typeof OptimizedResearchReducer>
};

export default configureStore({
	reducer: {
		mainResearch: MainResearchReducer,
		refundModalData: RefundModalReducer,
		optimizedResearch: OptimizedResearchReducer
	}
});
