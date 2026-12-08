import { fireEvent, render, screen } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { saveProfile } from "../api";
import Onboarding from "./Onboarding";

vi.mock("../api", () => ({ saveProfile: vi.fn() }));

describe("Onboarding", () => {
  beforeEach(() => {
    vi.mocked(saveProfile).mockReset();
    vi.mocked(saveProfile).mockResolvedValue({
      investableAmount: 10_000,
      riskTolerance: "MEDIUM",
      timeHorizon: "YEARS_1_TO_5",
      includedSectors: "",
      avoidedSectors: "",
    });
  });

  it("opens recommendations after the investor profile is saved", async () => {
    const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });

    render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={["/onboarding"]}>
          <Routes>
            <Route path="/onboarding" element={<Onboarding />} />
            <Route path="/recommendations" element={<h1>Recommendations page</h1>} />
          </Routes>
        </MemoryRouter>
      </QueryClientProvider>,
    );

    fireEvent.click(screen.getByRole("button", { name: /build my recommendations/i }));

    expect(await screen.findByRole("heading", { name: "Recommendations page" })).toBeInTheDocument();
    expect(vi.mocked(saveProfile).mock.calls[0][0]).toEqual({
      investableAmount: 10_000,
      riskTolerance: "MEDIUM",
      timeHorizon: "YEARS_1_TO_5",
      includedSectors: "",
      avoidedSectors: "",
    });
  });
});
