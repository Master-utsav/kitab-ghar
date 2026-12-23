"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import { ReceiptText, RefreshCw, Search } from "lucide-react";
import { toast } from "sonner";
import { paymentApi } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import type { PaymentDto, PaymentStatus } from "@/types/api";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { extractErrorMessage, formatCurrency, formatDate } from "@/lib/utils";

function statusVariant(status: PaymentStatus) {
  switch (status) {
    case "COMPLETED":
      return "sage" as const;
    case "PENDING":
      return "amber" as const;
    case "FAILED":
      return "destructive" as const;
    case "REFUNDED":
    default:
      return "secondary" as const;
  }
}

export default function PaymentsPage() {
  const router = useRouter();
  const { loading: authLoading, isAuthenticated } = useAuth();
  const [payments, setPayments] = useState<PaymentDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [orderSearch, setOrderSearch] = useState("");

  const fetchMyPayments = useCallback(async () => {
    setLoading(true);
    try {
      const { data } = await paymentApi.my();
      setPayments(data.object || []);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Unable to fetch orders"));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (!authLoading && !isAuthenticated) {
      router.replace("/login");
      return;
    }
    if (!authLoading && isAuthenticated) {
      fetchMyPayments();
    }
  }, [authLoading, isAuthenticated, router, fetchMyPayments]);

  const handleOrderLookup = async (e: React.FormEvent) => {
    e.preventDefault();
    const q = orderSearch.trim();
    if (!q) {
      fetchMyPayments();
      return;
    }
    setLoading(true);
    try {
      const { data } = await paymentApi.byOrder(q);
      setPayments(data.object || []);
    } catch (err) {
      toast.error(extractErrorMessage(err, "Order lookup failed"));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6">
      <div className="flex flex-col gap-4 border-b border-border pb-6 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-medium uppercase tracking-[0.18em] text-primary">
            Ledger
          </p>
          <h1 className="mt-1 font-serif text-3xl font-bold">
            My Orders &amp; Payments
          </h1>
        </div>
        <form onSubmit={handleOrderLookup} className="flex gap-2">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
            <Input
              value={orderSearch}
              onChange={(e) => setOrderSearch(e.target.value)}
              placeholder="Find by Order ID..."
              className="pl-9 w-52"
            />
          </div>
          <Button type="submit" variant="outline">
            Lookup
          </Button>
          <Button
            type="button"
            variant="ghost"
            size="icon"
            onClick={() => {
              setOrderSearch("");
              fetchMyPayments();
            }}
            title="Refresh"
          >
            <RefreshCw className="h-4 w-4" />
          </Button>
        </form>
      </div>

      {loading ? (
        <div className="mt-6 space-y-3">
          {Array.from({ length: 3 }).map((_, i) => (
            <div
              key={i}
              className="h-24 animate-pulse rounded-lg border border-border bg-secondary/70"
            />
          ))}
        </div>
      ) : payments.length === 0 ? (
        <Card className="mt-8 border-dashed">
          <CardContent className="py-14 text-center">
            <ReceiptText className="mx-auto h-10 w-10 text-muted-foreground/60" />
            <h2 className="mt-3 font-serif text-xl font-semibold">
              No payment entries yet
            </h2>
            <p className="mt-1 text-sm text-muted-foreground">
              Browse the catalog to place your first book order.
            </p>
            <Button className="mt-5" asChild>
              <Link href="/books">Explore Catalog</Link>
            </Button>
          </CardContent>
        </Card>
      ) : (
        <div className="mt-6 overflow-x-auto rounded-lg border border-border bg-card">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-border bg-secondary/60 text-left text-xs uppercase tracking-wider text-muted-foreground">
                <th className="px-4 py-3 font-medium">Order ID</th>
                <th className="px-4 py-3 font-medium">Transaction Ref</th>
                <th className="px-4 py-3 font-medium">Method</th>
                <th className="px-4 py-3 font-medium">Amount</th>
                <th className="px-4 py-3 font-medium">Status</th>
                <th className="px-4 py-3 font-medium">Date</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border/70">
              {payments.map((p) => (
                <tr key={p.paymentId} className="hover:bg-secondary/35">
                  <td className="px-4 py-3 font-mono text-xs font-medium">
                    {p.orderId}
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-muted-foreground">
                    {p.transactionReference}
                  </td>
                  <td className="px-4 py-3 text-xs">{p.paymentMethod}</td>
                  <td className="px-4 py-3 font-serif font-semibold">
                    {formatCurrency(p.amount, p.currency)}
                  </td>
                  <td className="px-4 py-3">
                    <Badge variant={statusVariant(p.status)}>{p.status}</Badge>
                  </td>
                  <td className="px-4 py-3 text-xs text-muted-foreground">
                    {formatDate(p.createdAt)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
